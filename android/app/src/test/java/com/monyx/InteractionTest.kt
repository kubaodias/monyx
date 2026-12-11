package com.monyx

import androidx.compose.ui.graphics.Color
import com.monyx.data.AccountEntity
import com.monyx.data.MonyxRepository
import com.monyx.sync.Rejection
import com.monyx.sync.SyncEngine
import com.monyx.data.CategoryEntity
import com.monyx.ui.add.AddSaveSlot
import com.monyx.ui.add.AddViewModel
import com.monyx.ui.add.EntryKind
import com.monyx.ui.add.categoryMarkOf
import com.monyx.ui.add.familyHasChildren
import com.monyx.ui.budget.BudgetBand
import com.monyx.ui.budget.PlanDraft
import com.monyx.ui.accountCarriedToLedger
import com.monyx.ui.budget.PlanState
import com.monyx.ui.budget.PlanningState
import com.monyx.ui.budget.planningState
import com.monyx.ui.monthSwipeShift
import com.monyx.ui.budget.overBudgetBand
import com.monyx.ui.overview.OverviewViewModel
import com.monyx.ui.overview.PieSlice
import com.monyx.ui.overview.sliceIdAt
import com.monyx.ui.theme.Palette
import com.monyx.ui.transactions.TransactionsViewModel
import com.monyx.ui.transactions.filterableFamilies
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The parts of the newly interactive UI that are decidable without a device.
 *
 * Tapping a pie slice and reading a subcategory's colour are both things an
 * emulator verifies badly — a mis-tap and a correct-but-wrong-slice hit look
 * identical in a screenshot — so the arithmetic behind them is tested here.
 */
class InteractionTest {

    private fun slice(id: String, minor: Long) = PieSlice(id, id, minor, Color.Black)

    // Three equal slices: each owns exactly 120 degrees, clockwise from twelve.
    private val thirds = listOf(slice("a", 100), slice("b", 100), slice("c", 100))

    @Test
    fun `twelve o'clock lands on the first slice`() {
        assertEquals("a", sliceIdAt(thirds, 300, 0f))
    }

    @Test
    fun `each third owns its own arc`() {
        assertEquals("a", sliceIdAt(thirds, 300, 119f))
        assertEquals("b", sliceIdAt(thirds, 300, 121f))
        assertEquals("c", sliceIdAt(thirds, 300, 241f))
    }

    @Test
    fun `a boundary belongs to the slice that starts there, not the one that ends`() {
        assertEquals("b", sliceIdAt(thirds, 300, 120f))
        assertEquals("c", sliceIdAt(thirds, 300, 240f))
    }

    @Test
    fun `the far end of the ring stays on the last slice rather than falling through`() {
        // Sweeps are floats and need not sum to exactly 360. Landing in that gap
        // must not return null: the ring is fully covered as far as the user is
        // concerned, and a dead pixel at 359.99 reads as a broken chart.
        assertEquals("c", sliceIdAt(thirds, 300, 359.999f))
    }

    @Test
    fun `a slice worth nothing is never the answer`() {
        val withEmpty = listOf(slice("real", 100), slice("empty", 0))
        assertEquals("real", sliceIdAt(withEmpty, 100, 0f))
        assertEquals("real", sliceIdAt(withEmpty, 100, 359.99f))
    }

    @Test
    fun `an empty chart is not tappable`() {
        assertNull(sliceIdAt(emptyList(), 0, 10f))
        assertNull(sliceIdAt(thirds, 0, 10f))
    }

    // ------------------------------------------------------------- colours

    @Test
    fun `a subcategory with no colour of its own takes its parent's`() {
        val parent = Palette.colorForChild(childColor = "teal", parentColor = null, parentId = null, ownId = "p")
        val child = Palette.colorForChild(childColor = null, parentColor = "teal", parentId = "p", ownId = "c")
        assertEquals("an uncoloured child belongs to its family", parent, child)
    }

    @Test
    fun `a subcategory that HAS been given a colour keeps it`() {
        // The other half of "by default". Without this the colour picker in the
        // subcategory dialog is a control that silently does nothing.
        val parent = Palette.colorForChild(childColor = "teal", parentColor = null, parentId = null, ownId = "p")
        val child = Palette.colorForChild(childColor = "coral", parentColor = "teal", parentId = "p", ownId = "c")
        assertNotEquals(parent, child)
        assertEquals(Palette.color("coral"), child)
    }

    @Test
    fun `a root category keeps its own colour`() {
        assertEquals(
            Palette.color("violet"),
            Palette.colorForChild(childColor = "violet", parentColor = null, parentId = null, ownId = "p"),
        )
    }

    @Test
    fun `a parent with no colour still shares one deterministic colour with its children`() {
        // Both fall back to a hash, and the child must hash on the PARENT's id —
        // hashing on its own would split the family across two colours.
        val parent = Palette.colorForChild(null, null, null, "parent-id")
        val child = Palette.colorForChild(null, null, "parent-id", "child-id")
        assertEquals(parent, child)
    }

    @Test
    fun `different families still get different colours`() {
        val one = Palette.colorForChild("teal", null, null, "a")
        val two = Palette.colorForChild("coral", null, null, "b")
        assertNotEquals(one, two)
    }

    // ------------------------------------------------------------- keypad

    @Test
    fun `every icon key resolves to its own vector rather than the fallback`() {
        // A key written to a synced row must never stop resolving. "other" is
        // excluded on purpose: it IS the fallback vector, deliberately, so it is
        // the one key this check cannot distinguish.
        val fallback = Palette.icon("definitely-not-a-key")
        for ((key, _) in Palette.icons.filterNot { it.first == "other" }) {
            assertNotEquals("icon key '$key' silently fell back", fallback, Palette.icon(key))
        }
    }

    @Test
    fun `the icon set is distinct enough to be worth browsing`() {
        // The picker was widened from sixteen to fifty-odd; a duplicate vector
        // would be an invisible copy-paste slip in a long literal list.
        val vectors = Palette.icons.map { it.second }
        assertEquals("two keys share one icon", vectors.size, vectors.toSet().size)
    }

    // -------------------------------------------------- account filter

    @Test
    fun `no accounts picked means every account, not none`() {
        assertEquals(
            "an empty selection must mean no filter, not an empty overview",
            1,
            MonyxRepository.allAccounts(emptySet()),
        )
    }

    @Test
    fun `picking accounts turns the filter on`() {
        assertEquals(0, MonyxRepository.allAccounts(setOf("a")))
        assertEquals(0, MonyxRepository.allAccounts(setOf("a", "b")))
    }

    private fun toggle(current: Set<String>, id: String) = OverviewViewModel.toggledAccounts(
        current = current,
        id = id,
        defaults = setOf("portfel", "poduszka"),
        archived = setOf("wakacje"),
    )

    @Test
    fun `an account kept out of the summary is switched on as an extra`() {
        // Portfel and Poduszka are the default view; PZU is savings held elsewhere.
        assertEquals(setOf("portfel", "poduszka", "pzu", "wakacje"), toggle(emptySet(), "pzu"))
    }

    @Test
    fun `switching the extra off again returns to the default view`() {
        assertEquals(emptySet<String>(), toggle(setOf("portfel", "poduszka", "pzu", "wakacje"), "pzu"))
    }

    @Test
    fun `a default account switched off narrows the view and drops the archived fund`() {
        assertEquals(setOf("poduszka"), toggle(emptySet(), "portfel"))
        assertEquals(setOf("poduszka", "pzu"), toggle(setOf("portfel", "poduszka", "pzu", "wakacje"), "portfel"))
    }

    @Test
    fun `turning the last one off returns to the default view`() {
        assertEquals(emptySet<String>(), toggle(setOf("pzu"), "pzu"))
    }

    @Test
    fun `an archived account kept out of the summary never rides along`() {
        // A trip account can be both: finished AND paid for from outside the
        // household. It has no button — archived accounts get none — so if it
        // rode along with the counted archived fund, switching PZU on would put
        // its spending into the figures with nothing on screen able to take it
        // back out. Only accounts that COUNT are passed as `archived`, so the
        // set below is what the view model hands over.
        val switchedOn = OverviewViewModel.toggledAccounts(
            current = emptySet(),
            id = "pzu",
            defaults = setOf("portfel", "poduszka"),
            archived = setOf("wakacje"),
        )
        assertEquals(setOf("portfel", "poduszka", "pzu", "wakacje"), switchedOn)
        assertEquals("a trip nobody in the house paid for must stay out", false, "tatry" in switchedOn)
    }

    private fun isolate(current: Set<String>, id: String) = OverviewViewModel.isolatedAccounts(
        current = current,
        id = id,
        defaults = setOf("portfel", "poduszka"),
        archived = setOf("wakacje"),
    )

    @Test
    fun `holding a chip leaves that account on and the rest off`() {
        // The question people bring to the strip is "what does THIS account
        // look like on its own", which a toggle answers in as many taps as
        // there are other accounts.
        assertEquals(setOf("portfel"), isolate(emptySet(), "portfel"))
        assertEquals(setOf("pzu"), isolate(setOf("portfel", "poduszka"), "pzu"))
    }

    @Test
    fun `holding the chip that is already alone puts everything back`() {
        // The gesture has to undo itself, or somebody is stranded on one
        // account with no obvious way out.
        assertEquals(emptySet<String>(), isolate(setOf("portfel"), "portfel"))
    }

    @Test
    fun `isolating does not drag the archived fund along`() {
        // Archived ids ride with a selection that contains every default —
        // "all of them, plus" — and this is the opposite: a finished account's
        // history is not part of what one open account did.
        assertEquals(setOf("poduszka"), isolate(setOf("portfel", "poduszka", "wakacje"), "poduszka"))
    }

    @Test
    fun `isolating the only counted account is the default view`() {
        // "Only this one" is not a narrowing when there is nothing to narrow
        // from, and storing it as an explicit set would stop the stored value
        // following the account list.
        assertEquals(
            emptySet<String>(),
            OverviewViewModel.isolatedAccounts(
                current = emptySet(),
                id = "portfel",
                defaults = setOf("portfel"),
                archived = emptySet(),
            ),
        )
    }

    // ------------------------------------------- what the ledger can filter by

    private val ledgerAccounts = listOf(
        AccountEntity(id = "portfel", name = "Portfel"),
        AccountEntity(id = "pzu", name = "PZU", excludedFromSummary = 1),
        AccountEntity(id = "tatry", name = "Tatry 2026", archived = 1, excludedFromSummary = 1),
    )

    @Test
    fun `the ledger does not offer an archived account`() {
        assertEquals(
            listOf("portfel", "pzu"),
            TransactionsViewModel.filterableAccounts(ledgerAccounts, null).map { it.id },
        )
    }

    @Test
    fun `an account outside the summary is still offered`() {
        // Excluded is about whose money it is, archived about whether it is
        // finished with. Only the second one takes an account off this list.
        val offered = TransactionsViewModel.filterableAccounts(ledgerAccounts, null)
        assertEquals("savings held elsewhere are still a ledger you can read", true, offered.any { it.id == "pzu" })
    }

    @Test
    fun `the category filter groups the kinds and keeps each household order`() {
        // sortOrder is per-kind and both sequences start at zero, so the
        // table's `sortOrder, name` interleaves them: the menu read Dom,
        // Wypłata, Transport, Odsetki — neither list in the order Settings
        // shows, and nothing saying where one stopped.
        val categories = listOf(
            CategoryEntity(id = "wyplata", name = "Wypłata", kind = "income", sortOrder = 0),
            CategoryEntity(id = "dom", name = "Dom", kind = "expense", sortOrder = 0),
            CategoryEntity(id = "odsetki", name = "Odsetki", kind = "income", sortOrder = 1),
            CategoryEntity(id = "transport", name = "Transport", kind = "expense", sortOrder = 1),
            // A subcategory belongs to the second chip, not this one.
            CategoryEntity(id = "paliwo", name = "Paliwo", kind = "expense", parentId = "transport"),
        )
        assertEquals(
            listOf("dom", "transport", "wyplata", "odsetki"),
            filterableFamilies(categories).map { it.id },
        )
    }

    @Test
    fun `an archived account arriving from settings stays in the list`() {
        // Settings is the only route to it, and it lands with the filter already
        // set. Leave it out and the chip names an account its own dropdown does
        // not contain — a filter with no way back to "all".
        assertEquals(
            listOf("portfel", "pzu", "tatry"),
            TransactionsViewModel.filterableAccounts(ledgerAccounts, "tatry").map { it.id },
        )
    }

    // ---------------------------------------------------- the monthly plan

    private fun plan(planned: Long, assigned: Long, spent: Long = 0) =
        PlanState("2026-08", plannedMinor = planned, hasPlan = true, assignedMinor = assigned, spentMinor = spent)

    @Test
    fun `left to assign is what the plan has not handed out yet`() {
        assertEquals(200_00L, plan(planned = 600_00, assigned = 400_00).leftToAssignMinor)
    }

    @Test
    fun `a fully assigned month is finished, not over`() {
        // Zero is the goal of this screen, so it must not read as an error.
        val finished = plan(planned = 600_00, assigned = 600_00)
        assertEquals(0L, finished.leftToAssignMinor)
        assertEquals("zero assigned-to-spare is not over-assigning", false, finished.overAssigned)
    }

    @Test
    fun `handing out more than exists is over-assigned`() {
        val over = plan(planned = 600_00, assigned = 650_00)
        assertEquals(-50_00L, over.leftToAssignMinor)
        assertEquals(true, over.overAssigned)
    }

    @Test
    fun `left to spend counts every expense, budgeted or not`() {
        // The distinction that matters: 500 was handed out, but 550 was spent —
        // 50 of it in categories with no budget at all. Left to spend must see
        // that, or the headline figure quietly lies.
        val state = plan(planned = 600_00, assigned = 500_00, spent = 550_00)
        assertEquals(100_00L, state.leftToAssignMinor)
        assertEquals(50_00L, state.leftToSpendMinor)
    }

    @Test
    fun `overspending the month goes negative rather than clamping`() {
        assertEquals(-25_00L, plan(planned = 600_00, assigned = 600_00, spent = 625_00).leftToSpendMinor)
    }

    @Test
    fun `an unplanned month has no answer, rather than a wrong one`() {
        // Caught on screen: categories carry their limits forward, so a month
        // nobody has planned yet already has thousands assigned against a total
        // of nothing. Subtracting produced a large red negative on a card whose
        // own subtitle said "no plan yet".
        val carriedForward = PlanState("2026-08", hasPlan = false, assignedMinor = 425_000, spentMinor = 520_300)
        assertNull("no plan means no figure at all", carriedForward.leftToAssignMinor)
        assertNull(carriedForward.leftToSpendMinor)
        assertEquals("an unplanned month must not look over-assigned", false, carriedForward.overAssigned)
    }

    @Test
    fun `a month that ended in the red takes the shortfall out of this one`() {
        // September 2026: Portfel closed August at -1 111,86, the plan is 19 600
        // and 16 640,32 has gone. Without the carry-over this read 2 959,68 left.
        val september = plan(planned = 19_600_00, assigned = 0, spent = 16_640_32)
            .copy(carryOverMinor = -1_111_86, carryOverAccounts = listOf("Portfel"))
        assertEquals(1_847_82L, september.leftToSpendMinor)
        assertEquals(true, september.hasCarryOver)
    }

    @Test
    fun `money left over last month adds to this one`() {
        val carried = plan(planned = 1_000_00, assigned = 0, spent = 200_00)
            .copy(carryOverMinor = 300_00, carryOverAccounts = listOf("Portfel"))
        assertEquals(1_100_00L, carried.leftToSpendMinor)
    }

    @Test
    fun `no spending last month means nothing is carried`() {
        val first = plan(planned = 1_000_00, assigned = 0, spent = 200_00)
        assertEquals(false, first.hasCarryOver)
        assertEquals(800_00L, first.leftToSpendMinor)
    }

    @Test
    fun `left to assign takes last month's shortfall off the top`() {
        // October 2026, from the screen: 20 000 of income, Portfel 4 186,58 in
        // the red, 16 355 already handed out. This read +3 645 — room to plan
        // another three and a half thousand złoty that does not exist.
        val october = plan(planned = 20_000_00, assigned = 16_355_00)
            .copy(carryOverMinor = -4_186_58, carryOverAccounts = listOf("Portfel"))
        assertEquals(15_813_42L, october.availableMinor)
        assertEquals(-541_58L, october.leftToAssignMinor)
        assertEquals("already past the line, and it must say so", true, october.overAssigned)
    }

    @Test
    fun `money left over last month is there to be assigned`() {
        // The same rule in the other direction: a surplus is money you may
        // give a job to, not just money that quietly widens "left to spend".
        val carried = plan(planned = 1_000_00, assigned = 1_000_00)
            .copy(carryOverMinor = 300_00, carryOverAccounts = listOf("Portfel"))
        assertEquals(300_00L, carried.leftToAssignMinor)
        assertEquals(false, carried.overAssigned)
    }

    @Test
    fun `both figures start from the same pot`() {
        // The defect this guards: the two differed by the carry-over, so one
        // line of the card said the month had 20 000 and another said 15 813,42.
        // They may differ by assigned-versus-spent and by nothing else.
        val state = plan(planned = 19_600_00, assigned = 12_000_00, spent = 16_640_32)
            .copy(carryOverMinor = -1_111_86, carryOverAccounts = listOf("Portfel"))
        val assignedVsSpent = state.spentMinor - state.assignedMinor
        assertEquals(assignedVsSpent, state.leftToAssignMinor!! - state.leftToSpendMinor!!)
    }

    @Test
    fun `the headline says how far over, not how negative`() {
        // The card leads with this figure now, and it is printed as a size with
        // the word above it carrying the direction — the way every category row
        // in the list below has always put it.
        val over = plan(planned = 600_00, assigned = 0, spent = 625_00)
        assertEquals(-25_00L, over.leftToSpendMinor)
        assertEquals(25_00L, over.overspentMinor)
    }

    @Test
    fun `a month still inside its means has no overspend to report`() {
        assertNull(plan(planned = 600_00, assigned = 0, spent = 400_00).overspentMinor)
        // Level to the grosz is inside it: nothing has been passed.
        assertNull(plan(planned = 600_00, assigned = 0, spent = 600_00).overspentMinor)
    }

    @Test
    fun `an unplanned month is not overspent, however much has gone`() {
        // Same rule as the two figures above: with no plan there is nothing to
        // be over, and the card shows an em dash rather than an alarm.
        assertNull(PlanState("2026-08", hasPlan = false, spentMinor = 520_300).overspentMinor)
    }

    @Test
    fun `the pot catches up with the account once money has arrived`() {
        // October 2026, every figure off the phone: the plan was 22 483,98,
        // 24 431,00 came in, 18 122,74 went out, Portfel closed September
        // 5 128,98 in the red. Against the plan alone "left to spend" read
        // -767,74 while the account itself held 1 179,28, and the card had to
        // grow a line explaining that 1 947,02 of what arrived was never in the
        // plan. Against max(plan, income) it simply reads the account.
        val october = plan(planned = 22_483_98, assigned = 0, spent = 18_122_74)
            .copy(
                incomeMinor = 24_431_00,
                carryOverMinor = -5_128_98,
                carryOverAccounts = listOf("Portfel"),
            )
        assertEquals(19_302_02L, october.availableMinor)
        assertEquals(1_179_28L, october.leftToSpendMinor)
        val inTheAccountToday = october.carryOverMinor + october.incomeMinor - october.spentMinor
        assertEquals("the figure the household asked about", inTheAccountToday, october.leftToSpendMinor)
    }

    @Test
    fun `money that arrived is a floor under the plan, never a ceiling`() {
        // November 2026: a round 22 000,00 typed, 24 450,00 actually in. The
        // typed figure cannot make the month poorer than it is.
        val november = plan(planned = 22_000_00, assigned = 19_099_00, spent = 6_266_36)
            .copy(
                incomeMinor = 24_450_00,
                carryOverMinor = 387_19,
                carryOverAccounts = listOf("Portfel"),
            )
        assertEquals(24_837_19L, november.availableMinor)
        assertEquals(5_738_19L, november.leftToAssignMinor)
        assertEquals(18_570_83L, november.leftToSpendMinor)
    }

    @Test
    fun `a forecast bigger than what has landed still leads`() {
        // The first week of a month: 30 000 expected, 2 000 in. Planning ahead
        // of the money is the whole reason the stored figure survives, and the
        // max rule must not quietly reduce it to what has arrived so far.
        val early = plan(planned = 30_000_00, assigned = 0).copy(incomeMinor = 2_000_00)
        assertEquals(30_000_00L, early.availableMinor)
        assertEquals(30_000_00L, early.forecastMinor)
    }

    @Test
    fun `a forecast the month has overtaken is not shown`() {
        // Nothing left for the line to say: the pot is income plus the
        // carry-over, and the two lines beneath it add up to it.
        assertNull(plan(planned = 22_000_00, assigned = 0).copy(incomeMinor = 24_450_00).forecastMinor)
    }

    @Test
    fun `the column adds up when what arrived is the first term`() {
        // The card is written as a sum, so the two rows above the rule have to
        // make the figure below it with nothing hidden in between: what came
        // in, plus what last month left, is the budget. The honesty of the
        // layout is this equality, not the pixels.
        val november = plan(planned = 22_000_00, assigned = 19_099_00, spent = 6_266_36)
            .copy(
                incomeMinor = 24_450_00,
                carryOverMinor = 387_19,
                carryOverAccounts = listOf("Portfel"),
            )
        assertNull("so the first row is the income", november.forecastMinor)
        assertEquals(november.availableMinor, november.incomeMinor + november.carryOverMinor)
        // And the column keeps going, down to the one big figure at its foot.
        assertEquals(
            november.leftToSpendMinor,
            november.incomeMinor + november.carryOverMinor - november.spentMinor,
        )
    }

    @Test
    fun `the column adds up when the forecast is the first term`() {
        // Same rule on a month the plan still leads: the first row is then the
        // forecast, and it is the forecast that must make the budget - which is
        // why the card prints what has arrived as a hint under it rather than
        // as a row of its own. A row would be a term, and the sum would be
        // 2 000,00 out.
        val early = plan(planned = 30_000_00, assigned = 0, spent = 1_200_00)
            .copy(
                incomeMinor = 2_000_00,
                carryOverMinor = 387_19,
                carryOverAccounts = listOf("Portfel"),
            )
        val forecast = early.forecastMinor
        assertEquals(30_000_00L, forecast)
        assertEquals(early.availableMinor, forecast!! + early.carryOverMinor)
        assertEquals(
            early.leftToSpendMinor,
            forecast + early.carryOverMinor - early.spentMinor,
        )
    }

    @Test
    fun `a month nobody planned still has a pot once money arrives`() {
        // The ritual this retires: a card of em dashes on the ninth of a month
        // with pay in the account, because nobody had opened a sheet to type a
        // figure the app could already see.
        val unplanned = PlanState(
            "2026-11",
            hasPlan = false,
            assignedMinor = 19_099_00,
            spentMinor = 6_266_36,
            incomeMinor = 24_450_00,
            carryOverMinor = 387_19,
            carryOverAccounts = listOf("Portfel"),
        )
        assertEquals(true, unplanned.hasPot)
        assertEquals(24_837_19L, unplanned.availableMinor)
        assertEquals(5_738_19L, unplanned.leftToAssignMinor)
        assertNull("nothing typed, so nothing to print as a forecast", unplanned.forecastMinor)
    }

    @Test
    fun `a month with neither a plan nor any income has no answer`() {
        // The one state that still shows em dashes, and the only honest one:
        // limits carry forward, so without a pot the card would read thousands
        // over-assigned against a total of nothing.
        val empty = PlanState("2026-12", hasPlan = false, assignedMinor = 19_099_00)
        assertEquals(false, empty.hasPot)
        assertNull(empty.leftToAssignMinor)
        assertNull(empty.leftToSpendMinor)
        assertEquals(false, empty.overAssigned)
    }

    @Test
    fun `78 grosze over the budget is not an alarm`() {
        // The household's own case: the limits were being filled in to the last
        // grosz and the ninth one tipped 24 837,97 over a 24 837,19 budget. The
        // card lit up as loudly as a month three thousand overdrawn, while every
        // row under it was drawing the same overshoot in amber.
        val november = plan(planned = 22_000_00, assigned = 24_837_97, spent = 6_266_36)
            .copy(
                incomeMinor = 24_450_00,
                carryOverMinor = 387_19,
                carryOverAccounts = listOf("Portfel"),
            )
        assertEquals(24_837_19L, november.availableMinor)
        assertEquals(-78L, november.leftToAssignMinor)
        // Over is still a fact, and the line still says so, as a size.
        assertEquals(true, november.overAssigned)
        // It is the ALARM that is reserved for an overshoot worth acting on.
        assertEquals(false, november.seriouslyOverAssigned)
    }

    @Test
    fun `handing out hundreds more than the month has is`() {
        val overdrawn = plan(planned = 24_450_00, assigned = 25_000_00, spent = 0)
            .copy(incomeMinor = 24_450_00)
        assertEquals(true, overdrawn.seriouslyOverAssigned)
    }

    @Test
    fun `the same threshold governs spending, and it is the rows' own`() {
        val base = plan(planned = 0, assigned = 0, spent = 0).copy(incomeMinor = 24_837_19)
        // One per cent of 24 837,19 is 248,37. A hundred złoty past the month's
        // money is over — the headline says "przekroczono o 100,00" — and it is
        // amber, not red.
        val hair = base.copy(spentMinor = 24_937_19)
        assertEquals(100_00L, hair.overspentMinor)
        assertEquals(false, hair.seriouslyOverspent)
        // Three hundred is past the threshold, and the rows and the card agree
        // on where that is because they ask the same function.
        val serious = base.copy(spentMinor = 25_137_19)
        assertEquals(300_00L, serious.overspentMinor)
        assertEquals(true, serious.seriouslyOverspent)
        assertEquals(
            BudgetBand.Over,
            overBudgetBand(serious.spentMinor, serious.availableMinor),
        )
    }

    @Test
    fun `a month with no pot has nothing to be over, loudly or quietly`() {
        // Limits carry forward, so this month starts out with 19 099,00 handed
        // out against a pot that does not exist. Neither flag may fire.
        val empty = PlanState("2026-12", hasPlan = false, assignedMinor = 19_099_00, spentMinor = 500_00)
        assertEquals(false, empty.overAssigned)
        assertEquals(false, empty.seriouslyOverAssigned)
        assertEquals(false, empty.seriouslyOverspent)
    }

    @Test
    fun `the overview's account comes with you to the ledger`() {
        // "jak mam wybrane konto jedno na panelu glownym to klikniecie na
        // transakcje powinno go ustawic w wyszukiwaniu transakcji" — the same
        // statement the Dodaj button has listened for all along, now heard by
        // the tab beside it.
        assertEquals("acc-cash", accountCarriedToLedger(Destinations.OVERVIEW, "acc-cash"))
    }

    @Test
    fun `the household's overview carries no account`() {
        // Nothing selected is not a selection of nothing to look for.
        assertEquals(null, accountCarriedToLedger(Destinations.OVERVIEW, null))
    }

    @Test
    fun `a save on the keypad lands on an unfiltered ledger`() {
        // The keypad's save goes to the ledger through the same function, to
        // show the row that was just entered. A filter it never asked for could
        // hide exactly that row — the account strip on the overview has nothing
        // to do with where this one was filed.
        assertEquals(null, accountCarriedToLedger(Destinations.ADD, "acc-cash"))
        // And a tab tap from the ledger itself is the reset it has always been.
        assertEquals(null, accountCarriedToLedger(Destinations.TRANSACTIONS, "acc-cash"))
        assertEquals(null, accountCarriedToLedger(Destinations.BUDGET, "acc-cash"))
        // No destination at all, which is what the controller answers before
        // the graph has settled.
        assertEquals(null, accountCarriedToLedger(null, "acc-cash"))
    }

    @Test
    fun `dragging left asks for the month that comes after`() {
        // Whichever way round it feels, it has to match every other page of
        // anything: what you pull into view is what comes next. The arrows are
        // the opposite on purpose — they point at what they fetch.
        val threshold = 56f
        assertEquals(1L, monthSwipeShift(-60f, threshold))
        assertEquals(-1L, monthSwipeShift(60f, threshold))
    }

    @Test
    fun `a drag short of the threshold changes nothing`() {
        // A sloppy vertical flick carries a few pixels sideways with it, and a
        // ledger that jumped a month on every scroll would be unusable.
        val threshold = 56f
        assertEquals(null, monthSwipeShift(0f, threshold))
        assertEquals(null, monthSwipeShift(-55.9f, threshold))
        assertEquals(null, monthSwipeShift(12f, threshold))
        // Exactly at it counts: the latch fires once and the caller stops
        // asking, so there is no boundary to flicker across.
        assertEquals(1L, monthSwipeShift(-56f, threshold))
        assertEquals(-1L, monthSwipeShift(56f, threshold))
    }

    @Test
    fun `money nobody has handed out yet is the one state that asks for anything`() {
        // The report this came from: "w momencie planowania nie jest jasno
        // zaznaczone ze mam jeszcze pieniadze do zaplanowania". It is the only
        // state the tile takes a loud colour in, so it had better be the only
        // state there is something to do in.
        val november = plan(planned = 22_000_00, assigned = 20_355_00, spent = 6_266_36)
            .copy(
                incomeMinor = 24_450_00,
                carryOverMinor = 387_19,
                carryOverAccounts = listOf("Portfel"),
            )
        assertEquals(4_482_19L, november.leftToAssignMinor)
        assertEquals(PlanningState.ToPlan, november.planningState)
    }

    @Test
    fun `a month handed out to the last grosz has nothing left to ask`() {
        val finished = plan(planned = 600_00, assigned = 600_00)
        assertEquals(0L, finished.leftToAssignMinor)
        assertEquals(PlanningState.Settled, finished.planningState)
    }

    @Test
    fun `a month that has ended is not a month to plan`() {
        // 4 482,19 nobody handed out in October is not a task in November; the
        // headline stops offering it to be spent for the same reason.
        val october = plan(planned = 24_450_00, assigned = 19_967_81).copy(closed = true)
        assertEquals(4_482_19L, october.leftToAssignMinor)
        assertEquals(PlanningState.Settled, october.planningState)
    }

    @Test
    fun `being over is still reported on a month that has ended`() {
        // That is a fact about what happened, not an offer, so it keeps its
        // colour where "left to plan" loses its.
        val october = plan(planned = 24_450_00, assigned = 25_000_00).copy(closed = true)
        assertEquals(PlanningState.SeriouslyOver, october.planningState)
    }

    @Test
    fun `the tile uses the rows' threshold, not its own`() {
        val hair = plan(planned = 22_000_00, assigned = 24_837_97, spent = 0)
            .copy(incomeMinor = 24_450_00, carryOverMinor = 387_19)
        // 78 grosze: said in words, drawn in amber.
        assertEquals(PlanningState.Over, hair.planningState)
        val serious = hair.copy(assignedMinor = 25_500_00)
        assertEquals(PlanningState.SeriouslyOver, serious.planningState)
    }

    @Test
    fun `a month with no pot has no planning to report`() {
        // Limits carry forward, so this month opens 19 099,00 handed out
        // against nothing at all. The tile does not draw rather than drawing a
        // large red number about a budget nobody has set.
        val empty = PlanState("2026-12", hasPlan = false, assignedMinor = 19_099_00)
        assertEquals(null, empty.planningState)
    }

    @Test
    fun `a shortfall bigger than the plan leaves nothing to assign`() {
        // Available goes negative rather than clamping at zero: the month is
        // underwater before it starts, and rounding that up to "0 left" is the
        // one reading that would make it look survivable.
        val underwater = plan(planned = 1_000_00, assigned = 0)
            .copy(carryOverMinor = -1_500_00, carryOverAccounts = listOf("Portfel"))
        assertEquals(-500_00L, underwater.availableMinor)
        assertEquals(-500_00L, underwater.leftToAssignMinor)
        assertEquals(true, underwater.overAssigned)
    }

    // ------------------------------------------- planning a month, in the sheet

    // November 2026, off the phone: Portfel closed October 387,19 to the good,
    // 24 450,00 has come in (800+ on the 6th, pay on the 9th), nine limits add
    // up to 19 099,00, and the plan says a round 22 000,00 somebody typed.
    private fun november(typed: Long = 22_000_00, income: Long = 24_450_00) = PlanDraft(
        typedMinor = typed,
        assignedMinor = 19_099_00,
        carryOverMinor = 387_19,
        incomeMinor = income,
    )

    @Test
    fun `the sheet and the card count the same pot`() {
        // The defect this guards: the sheet said `typed - assigned` while the
        // card behind it said `typed + carry-over - assigned`, both on screen
        // at once, 387,19 apart. It now applies the card's rule, max included.
        val draft = november()
        assertEquals(24_837_19L, draft.availableMinor)
        assertEquals(5_738_19L, draft.leftToAssignMinor)
        val card = plan(planned = 22_000_00, assigned = 19_099_00)
            .copy(incomeMinor = 24_450_00, carryOverMinor = 387_19, carryOverAccounts = listOf("Portfel"))
        assertEquals(card.leftToAssignMinor, draft.leftToAssignMinor)
        assertEquals(card.availableMinor, draft.availableMinor)
    }

    @Test
    fun `typing less than has arrived changes nothing, and the sheet says so`() {
        // Which is why the field can be called a forecast and nothing else: it
        // is only ever read when it beats the account. Reported from the phone
        // within the hour of shipping the max rule — "if I change it I don't
        // see it changing anything in the budget" — so the state that looks
        // like a dead control has to carry a sentence of its own.
        val lower = november(typed = 15_000_00)
        assertEquals(november().availableMinor, lower.availableMinor)
        assertEquals(false, lower.short)
        assertEquals(true, lower.belowIncome)
    }

    @Test
    fun `a forecast that is doing work needs no explanation`() {
        // Above what arrived, and in the month this sheet is actually for: one
        // nothing has landed in yet. Every keypress moves the figures, so the
        // line would be noise.
        assertEquals(false, november(typed = 30_000_00).belowIncome)
        assertEquals(false, november(typed = 15_000_00, income = 0).belowIncome)
    }

    @Test
    fun `a forecast above what arrived moves the figures as it is typed`() {
        val ambitious = november(typed = 30_000_00)
        assertEquals(30_387_19L, ambitious.availableMinor)
        assertEquals(11_288_19L, ambitious.leftToAssignMinor)
    }

    @Test
    fun `typing less than has been handed out says so in red`() {
        // Only when there is no income to cover it — a month being planned
        // before its pay lands, which is the one time this sheet is opened.
        val lean = november(typed = 15_000_00, income = 0)
        assertEquals(-3_711_81L, lean.leftToAssignMinor)
        assertEquals(true, lean.short)
        assertEquals(false, november(income = 0).short)
    }

    // ------------------------------------------------- what the server kept

    private fun rejection(id: String?, reason: String) = Rejection("month_plans", id, reason)

    @Test
    fun `rows the server did not refuse are accepted`() {
        assertEquals(
            listOf("a", "c"),
            SyncEngine.acceptedIds(listOf("a", "b", "c"), listOf(rejection("b", "bad_period"))),
        )
    }

    @Test
    fun `a refusal that names no row accepts nothing from that table`() {
        // The one that cost a month plan. "unknown_table" carries id = null,
        // because the server never parsed a row to have an id for. Subtracting
        // it by id removes nothing, so the whole batch read as accepted, pending
        // was cleared, and the row existed on exactly one phone forever.
        assertEquals(
            emptyList<String>(),
            SyncEngine.acceptedIds(listOf("a", "b"), listOf(rejection(null, "unknown_table"))),
        )
    }

    @Test
    fun `a table nobody refused is accepted whole`() {
        assertEquals(listOf("a", "b"), SyncEngine.acceptedIds(listOf("a", "b"), emptyList()))
    }

    @Test
    fun `a row sent without an id is not reported back as accepted`() {
        // Nothing can clear a flag on a row that has no id to clear it by.
        assertEquals(listOf("a"), SyncEngine.acceptedIds(listOf("a", null), emptyList()))
    }

    @Test
    fun `icon and colour keys are unique`() {
        assertEquals(Palette.icons.size, Palette.icons.map { it.first }.toSet().size)
        assertEquals(Palette.colors.size, Palette.colors.map { it.first }.toSet().size)
    }
}

/**
 * Which stored ids the account strip is still allowed to act on.
 *
 * The remembered selection outlives what it names, and an id nothing on screen
 * can reach is money in the figures with no way to take it back out.
 */
class VisibleSelectionTest {

    private fun account(id: String, archived: Int = 0, outside: Int = 0) =
        AccountEntity(
            id = id,
            name = id,
            archived = archived,
            excludedFromSummary = outside,
        )

    private val accounts = listOf(
        account("portfel"),
        account("oszczednosci", outside = 1),
        account("wakacje", archived = 1, outside = 1),
        account("stary-fundusz", archived = 1),
    )

    /**
     * The bug this was written for. An archived account that still counted rode
     * along with the default set, that set was persisted, and switching the
     * account out of the summary afterwards could not remove the stored id —
     * no tap could either. It moved one household's carry-over by 17 900 zł
     * while having no button on the screen at all.
     */
    @Test
    fun `an archived account kept out of the summary is dropped`() {
        val stored = setOf("portfel", "wakacje")
        assertEquals(setOf("portfel"), OverviewViewModel.visibleSelection(stored, accounts))
    }

    /** It has no button either, but it rides along by design. */
    @Test
    fun `an archived account that still counts is kept`() {
        val stored = setOf("portfel", "stary-fundusz")
        assertEquals(stored, OverviewViewModel.visibleSelection(stored, accounts))
    }

    /** Outside the summary but open: it has a button, so it stays. */
    @Test
    fun `an open account outside the summary is kept`() {
        val stored = setOf("portfel", "oszczednosci")
        assertEquals(stored, OverviewViewModel.visibleSelection(stored, accounts))
    }

    @Test
    fun `an id no account answers to is dropped`() {
        assertEquals(setOf("portfel"), OverviewViewModel.visibleSelection(setOf("portfel", "gone"), accounts))
    }

    /** Nothing left that can be seen means all accounts, not no accounts. */
    @Test
    fun `a selection of nothing but invisible ids collapses to empty`() {
        assertEquals(emptySet<String>(), OverviewViewModel.visibleSelection(setOf("wakacje", "gone"), accounts))
    }

    @Test
    fun `the default empty selection is left alone`() {
        assertEquals(emptySet<String>(), OverviewViewModel.visibleSelection(emptySet(), accounts))
    }

    // ------------------------------------------- the category on the amount line

    private val rachunki = CategoryEntity(id = "c-bills", name = "Rachunki", kind = "expense")
    private val prad = CategoryEntity(
        id = "c-power",
        parentId = "c-bills",
        name = "Prąd",
        kind = "expense",
    )
    private val dom = CategoryEntity(id = "c-home", name = "Dom", kind = "expense")
    private val family = listOf(rachunki, prad, dom)

    /** The hue a subcategory is drawn in belongs to its parent, so the mark's
     *  colour has to come out of the root and not out of the child. */
    private val hue: (CategoryEntity) -> Color = { c ->
        if (c.id == rachunki.id) Color.Red else Color.Blue
    }

    @Test
    fun `a chosen family is its own mark`() {
        val mark = categoryMarkOf(family, rachunki.id, hue)
        assertEquals("Rachunki", mark?.name)
        assertEquals(rachunki.id, mark?.id)
        assertEquals(Color.Red, mark?.color)
        assertEquals("filled, not ringed: this IS the answer", false, mark?.family)
    }

    /**
     * The rule the owner asked for in as many words: picking a subcategory does
     * not change what the amount line says. It is the family either way, which
     * is also the category the grid has stopped listing — the two read the same
     * function so they cannot disagree.
     */
    @Test
    fun `a chosen subcategory still shows its family`() {
        val mark = categoryMarkOf(family, prad.id, hue)
        assertEquals("Rachunki", mark?.name)
        assertEquals(rachunki.id, mark?.id)
        assertEquals(Color.Red, mark?.color)
        assertEquals("ringed: the answer came from in here", true, mark?.family)
    }

    @Test
    fun `nothing chosen is no mark at all`() {
        assertNull(categoryMarkOf(family, null, hue))
        assertNull(categoryMarkOf(family, "c-gone", hue))
    }

    /** A household can delete a parent and keep its children. The child is then
     *  the best answer there is, rather than no answer. */
    @Test
    fun `a subcategory whose parent is gone stands for itself`() {
        val mark = categoryMarkOf(listOf(prad), prad.id, hue)
        assertEquals("Prąd", mark?.name)
        assertEquals(false, mark?.family)
    }

    // --------------------------------------- what the Dodaj button picks up

    /**
     * Tapping Dodaj while the ledger is filtered to a category files the next
     * row under it — and the kind has to come with it, because the two lists
     * are the two kinds and nothing about an id says which one it is in.
     *
     * Decidable here and nowhere else: the filter lives in one screen's
     * ViewModel, the button is in the navigation bar, and the lookup is the
     * only part either of them can get wrong.
     */
    @Test
    fun `a category id resolves to the kind whose list it is in`() {
        val expense = listOf(rachunki, prad, dom)
        val income = listOf(CategoryEntity(id = "c-pay", name = "Wypłata", kind = "income"))

        assertEquals(EntryKind.Expense, AddViewModel.kindOf("c-bills", expense, income))
        assertEquals(EntryKind.Income, AddViewModel.kindOf("c-pay", expense, income))
        // A subcategory is a category: the filter offers families, but a jump
        // in from the summary can pin one of these.
        assertEquals(EntryKind.Expense, AddViewModel.kindOf("c-power", expense, income))
        // Deleted since the filter was set, or never there. Guessing a kind
        // here would put the screen on a category its grid does not list.
        assertNull(AddViewModel.kindOf("c-gone", expense, income))
    }

    // ------------------------------------------- when the grid pins a family

    /**
     * Whether the category grid is going to take a window for the open family,
     * which is the question the two screens with a note under the grid ask
     * before scrolling the note into view themselves.
     *
     * The bug it exists for: both of them scrolling the same list at the same
     * target, through each other, every frame of a keyboard animation.
     */
    @Test
    fun `the grid pins only when the chosen family has children`() {
        assertTrue(familyHasChildren(family, "c-bills"))
        // From the child, which is the same family and the same block.
        assertTrue(familyHasChildren(family, "c-power"))
        // A family with nothing under it is one cell, not a block.
        assertFalse(familyHasChildren(family, "c-home"))
        // Nothing chosen at all, and a choice the list does not hold.
        assertFalse(familyHasChildren(family, null))
        assertFalse(familyHasChildren(family, "c-gone"))
    }

    // ---------------------------------------------- the bar's middle button

    /**
     * The keypad's save button lives in the navigation bar now, which means the
     * button and the screen it commits are composed in different places. What
     * is decidable here is the handover itself: which of the two answers a tap
     * gets, and that an inactive slot gives neither.
     *
     * Worth pinning because the failure is a wrong row rather than a wrong
     * pixel — the bar reads one state and then runs a lambda between frames.
     */
    @Test
    fun `a tap on an unfinished entry is refused, not saved`() {
        val slot = AddSaveSlot()
        var saves = 0
        var refusals = 0

        assertEquals(false, slot.active)
        slot.tap()
        assertEquals("an inactive slot answers nothing", 0, saves + refusals)

        slot.offer(enabled = false, onSave = { saves++ }, onRefused = { refusals++ })
        assertEquals(true, slot.active)
        slot.tap()
        assertEquals(0, saves)
        assertEquals("the screen is asked to say what is missing", 1, refusals)

        slot.offer(enabled = true, onSave = { saves++ }, onRefused = { refusals++ })
        slot.tap()
        assertEquals(1, saves)
        assertEquals(1, refusals)
    }

    /**
     * Leaving the keypad — a different tab, or the rule editor opening over it
     * — takes the button back. Both lambdas go with it: they close over the
     * screen that has gone, and a tap arriving afterwards would commit a draft
     * nobody is looking at.
     */
    @Test
    fun `withdrawing the offer drops both answers with it`() {
        val slot = AddSaveSlot()
        var saves = 0
        var refusals = 0
        slot.offer(enabled = true, onSave = { saves++ }, onRefused = { refusals++ })

        slot.withdraw()

        assertEquals(false, slot.active)
        assertEquals(false, slot.enabled)
        slot.tap()
        assertEquals(0, saves)
        assertEquals(0, refusals)
    }
}
