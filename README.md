<p align="center">
  <img src="docs/logo.png" alt="" width="96">
</p>

<h1 align="center">Monyx</h1>

<p align="center">
  A shared household budget app for one family. Native Android, backend on
  Telnyx Edge Compute.<br>
  English and Polish interface, switchable in Settings.
</p>

## Screenshots

<table>
  <tr>
    <td align="center" width="14%"><img src="docs/screenshots/overview.png" alt="The month's income, spending and the difference between them, with account filters and a category breakdown" width="100%"></td>
    <td align="center" width="14%"><img src="docs/screenshots/trends.png" alt="Twelve months of spending as stacked bars by category, the budget as a red line over them, and a switch between a normal month and the selected one" width="100%"></td>
    <td align="center" width="14%"><img src="docs/screenshots/days.png" alt="One bar per day for the last thirty-one days, each stacked in its categories' colours, with the same category list underneath and a tap opening that day" width="100%"></td>
    <td align="center" width="14%"><img src="docs/screenshots/add.png" alt="Adding an expense on the built-in keypad" width="100%"></td>
    <td align="center" width="14%"><img src="docs/screenshots/history.png" alt="Transaction history with search, filters by account, category and subcategory, and rows from an unusual account marked with that account's name in its own colour" width="100%"></td>
    <td align="center" width="14%"><img src="docs/screenshots/budget.png" alt="Monthly plan and per-category budgets, with a bar that shows how far past a limit the spending went, and a limit that applies to the month being edited" width="100%"></td>
    <td align="center" width="14%"><img src="docs/screenshots/settings.png" alt="Accounts grouped by whether they count towards the summary, and categories, in settings" width="100%"></td>
  </tr>
  <tr>
    <td align="center"><b>Summary</b><br>the launch screen</td>
    <td align="center"><b>12 months</b><br>the same card, turned over</td>
    <td align="center"><b>31 days</b><br>and once more, day by day</td>
    <td align="center"><b>Add</b><br>keypad and calculator</td>
    <td align="center"><b>History</b><br>search and filter</td>
    <td align="center"><b>Budget</b><br>plan and limits</td>
    <td align="center"><b>Settings</b><br>accounts, categories</td>
  </tr>
</table>

The app opens on the summary. Add is in the middle of the bottom bar, or one
long-press on the launcher icon from the home screen; saving lands on the ledger
with the new row on screen. That same middle button is what saves: while the
keypad is up it reads **Zapisz**, so the screen carries one button rather than
its own bar stacked above the bar. It stays green throughout, and a tap it
cannot answer says what is still missing instead — see
[ADR 0010](docs/decisions/0010-the-save-button-is-not-a-keypad-key.md).

- **Summary** — what the chosen month earned, spent, and the difference between
  them, filtered by account. Tapping it turns the card over to show the last
  thirty days as a line and what is actually in the accounts, which is a
  position rather than a month. The breakdown card has three faces: this month as
  a pie, the last twelve months as stacked bars by category with the budget drawn
  over them as a red line so a month that went over is one you can see, or the
  last thirty-one days a day at a time. Tapping a bar moves the whole screen to
  that month; tapping a day opens what was bought on it, and the ledger for that
  day is one more tap from there — the whole day from the button, or one category
  of it by tapping that line of the day's legend. Whatever the screen is narrowed
  to goes with it: with one account lit in the strip, a slice, a day and Dodaj
  all stay on that account. The legend gives
  each category's monthly average — over the months the ledger actually covers —
  or that one month's spending, whichever the card is set to — one switch, shared
  by both faces and remembered, and the legend re-sorts itself to match. The eye at the end of a row hides
  the category from the chart; what is hidden sinks to the bottom and stays
  hidden on that phone alone, across launches. Tapping an account in the strip
  adds it to the figures or takes it out; holding one leaves it on its own, and
  holding it again puts everything back.
- **Add** — a keypad that is also a calculator, a note, any date including the
  future, and *Make it repeat* to turn the row being typed into a repeating rule.
  Wydatek and Przychód carry an arrow each — out of the household and into it —
  and it is the same control the rule editor asks the question with, as is the
  amount: the rule editor has the same 52sp figure, with the same keypad under
  it, rather than a decimal text field of its own. A rule can
  start in the past: it fills in every occurrence from its first date through
  today, and the editor says how many that will be before it saves.
  The family you pick rises into the slot beside the amount — circle and name —
  and leaves the grid, so the pair reads as the row being written however far
  the categories are scrolled. Picking a subcategory does not change it: the
  line says "Rachunki" and the grid below says which of them. One screen
  whichever order you work in: the tap on a family always pins its children
  under the amount with the other families one scroll up, and the keys stay
  under them for the figure, which is the thing most likely to want correcting.
  The edit sheet does the same, because it is the same question.
- **History** — the month, searchable, filtered by account, category and then
  subcategory, with any row that is not on the household's default account — the
  first one on the list — carrying that account's name in its own colour; pick a category and the rows are totalled above them, so "how much
  went on coffee" is a figure rather than an addition. Dragged sideways to step a
  month, as well as by the arrows at the top: this is the screen you scroll, so
  the switcher is a month of rows away from where the thumb is. Arriving from the
  overview with one account selected, the list arrives narrowed to it — the same
  statement the Dodaj button has always listened for. Pulled down to sync. Today and
  yesterday are labelled as such. Every figure here carries its unit, day
  headings included, and every figure that adds rows up is in złoty — a day
  holding euro purchases is converted, not summed in cents. The category menu
  lists the families in the order they were dragged, spending and earning in
  separate blocks. Narrow it to one account or one category and the Dodaj button
  starts the next transaction on that account, under that category — and the
  month goes with it from any of the three screens that share the switcher, so
  stepping back to September and reaching for Dodaj dates the row in September
  rather than today. Saving lands on the ledger for the month the row is
  actually in. The rows of an account that has been put away — archived *and*
  held outside the summary — are not in here at all: the way to ask about one is
  its row in Settings, which opens this screen pinned to it. An archived account
  that still counts keeps its rows in the list, because the month's figure counts
  them.
- **Budget** — what is left to spend this month, limits on main categories, and
  a warning before a limit is passed rather than after. The card is a column
  sum, in the order the money arrives: what came in, plus what last month left,
  a rule, the month's budget, less what has gone, a rule — and then the figure
  all of that was for, what is left to spend, or by how much the month went
  over. The bar under it measures spending against the month's budget. Planning
  is the other branch off the same subtotal, so it sits against that subtotal
  rather than at the foot of the card: a tile under the month's budget saying
  what is left to plan, or by how much more than the month has was handed out.
  It is coloured only while there is something to do — a month fully handed out,
  and a month that has ended, are grey. The
  month's budget is the larger of what came in and what you expected, plus last
  month's remainder — so a figure typed
  in advance can raise the month's pot but never make it poorer than the account
  already is, and a month nobody planned still shows real figures the moment pay
  lands. There is no ritual to start a month. Typing a figure is for planning
  ahead of the money, and the sheet that takes it says what is handed out and
  what is not — and says plainly when the figure being typed is below what has
  already arrived, because then it changes nothing. A month that has ended says "unspent" rather than offering money
  back. A limit applies to the
  month you set it in and carries forward from there; changing it later changes
  that month alone, unless you tick the box that carries the new figure on. A limit of zero is a limit: it means nothing may go here, which is not
  the same as having set none. The list is in the household's own category order
  and can be re-ordered by what is closest to its limit, what has been spent, or
  the size of the limit — a lens on one phone, remembered, never synced. Every
  figure here counts the default account alone, which is what a limit governs,
  and *Zobacz transakcje* opens the ledger narrowed the same way, so the rows add
  up to the bar that was tapped.
- **Settings** — accounts, categories (two levels, dragged into order),
  currencies, repeating rules, language, backup health, the update check and what
  every release changed, a tab each. Currencies is a switch per row: the nine
  with an NBP rate, plus anything added by hand — a code and the text to print
  after a figure — and the switched-on ones are what the pickers offer. Złoty and
  whatever an account holds are switched on and greyed out, which says they
  cannot go without a line of prose saying it. An added currency is on the list
  because somebody typed it, so switching it off removes it; the nine stay
  whether they are on or off. A code with no NBP rate keeps its own figures and
  stays out of the złoty totals, which the dialog says before it is added.
  Archiving an account only puts it away — out of the pickers, off the Overview's
  strip, out of the ledger's month list — and says nothing about the money:
  whether an account's balance and spending count is the one switch that says so,
  *Uwzględniaj w podsumowaniu*, and archiving no longer touches it. A trip
  account nobody funded carries what the trip cost as a negative balance, so
  taking it out of the summary used to RAISE the household's total by the cost of
  the trip and drop that spending out of its month. An account that really holds
  money and is finished with is best taken to zero first — a transfer to wherever
  the money went — because a pot with money left in it is not finished. A
  per-trip account is a good model and wants one thing to work as it promises: a
  transfer in, at the start of the trip or at the end. Funded, its expenses eat a
  real pot instead of digging a hole, and its closing balance says whether the
  trip stayed inside what was set aside for it. See
  [ADR 0023](docs/decisions/0023-archiving-hides-an-account-it-does-not-stop-counting-it.md).

One month switcher, pinned above the scroll so it never leaves the screen, the
same control in the same place on Summary, History and Budget: three views of one month, not three months. The arrows step to a
neighbour; the title opens a picker for anything else.

Money moved between accounts is a transfer — no category, and never counted as
spending anywhere. A transaction is tapped to edit it; the editor is the add
screen again, with Delete behind a confirmation and the row's sync state on it.

Release builds offer their own updates: on launch when a newer version exists,
with the notes of every version skipped, or on demand from Settings › Advanced.

Interface English, category names Polish: the names are rows that sync to every
device, so they are data the family owns, not translated copy. Switching the
interface language does not rename anyone's categories, though the app itself is
called Portfel on a Polish phone.

Captured on an emulator against a local database of demo data — not the
family's own numbers.

## Layout

```
monyx/
├── server/          Telnyx Edge Compute function (TypeScript)
├── android/         The app (Kotlin, Compose, Room)
├── scripts/         One-off operational scripts
└── docs/decisions/  ADRs — written when something surprised us
```

## Prerequisites

- Node ≥ 22.5 (for `node:sqlite` and `node --test`)
- `telnyx-edge` CLI ≥ 0.5.0 — below that the `sqldb` surface differs
- JDK 17+ and the Android SDK (platform 35, build-tools 35) for the app
- `JAVA_HOME` and `ANDROID_HOME` exported — Gradle, `apksigner` and the release
  script all need them, and macOS's `/usr/bin/java` stub answers "Unable to
  locate a Java Runtime" rather than falling back to anything

## Server

```sh
cd server
npm install
npm test          # 143 tests: sync, auth, budgets, voice, notes, releases, rates
npm run typecheck
telnyx-edge ship  # deploy
```

Bindings live in `telnyx.toml` and are read via
`import { env } from "@telnyx/edge-runtime"` — **never** off the second argument
to `fetch(req, env)`, which type-checks cleanly and is `undefined` at runtime.

### Schema changes

Migrations are numbered and untouchable once applied. A fix is a **new file**,
never an edit to an old one.

```sh
telnyx-edge storage sqldb migrations apply monyx --remote --migrations-dir server/migrations
```

### Currencies and exchange rates

Złoty is the reporting currency and is not configurable: every total the app
prints is in złoty. An account may hold another currency: nine have **rates** —
PLN, EUR, USD, GBP, CHF, CZK, SEK, NOK, DKK, which `fx_rates` prices per date —
and any other three-letter code can be **added by hand** in Settings › Waluty,
with the symbol to print after a figure. An added currency is stored, synced and
shown like any other; it simply has no rate, so its rows keep their own figure
and are left out of every złoty total — the same state a rated currency is in
before its first rate has synced. A phone offers złoty, whatever is switched on in
Settings › Waluty and whatever an account holds (which changes what the pickers
list and nothing else); the
symbols for the added ones are a **local** preference, so until the other phone
adds the same code it prints the code instead of the symbol. See
[ADR 0022](docs/decisions/0022-zloty-is-the-reporting-currency-and-a-rate-has-a-date.md).

Rates come from **NBP table A** (`api.nbp.pl`), the Polish central bank's own
mid rates: PLN-base, free, no key. A transaction converts at the rate on **its
own date**, a balance at today's, so a closed month's total does not move.

NBP publishes nothing on weekends or holidays — the API answers 404 — so each
closed day stores the previous publication carried forward, with `published_on`
recording which day's rate it actually is.

On the phone, an account's currency is picked in Settings and its balance is
shown in that currency; `Money.formatIn` is the only formatter that takes one,
while `Money.formatWithCurrency` prints a **total** and deliberately cannot be
handed anything but złoty.

**A currency belongs to a transaction**, not to its account. You can pay 15 EUR
with a złoty card, so on the keypad and in the edit sheet the **symbol beside
the amount** is the control that changes it: it follows the account by default
and can be changed per entry, where the figure it describes is being typed.
`accounts.currency` is now only the unit of the account's **opening balance**
and the currency a new entry on it **starts in**.

A repeating rule has no currency of its own yet, so its occurrences take their
account's — which is what every row did before, so nothing changed. A euro
subscription on a złoty card is the case that still needs a column on
`recurring_rules`.

**Conversion happens on the phone**, because every figure in the app is computed
locally in Room. `GET /rates` replicates `fx_rates` to the device during sync,
and the `ledger_pln` view (see `LedgerPln.kt`) exposes each transaction's amount
in złoty. The ten aggregates read `plnMinor` from that view; the conversion
lives in the view, once.

A **balance** converts differently from a **transaction**, on purpose. A balance
is a position now, so it is valued at one rate — the latest for a current
balance, the one in force on the as-of day for a past one. A month's spending is
converted row by row at the rate on each row's own date. Both are right and they
are not the same arithmetic; see `AccountBalance.plnMinor`.

**An account's balance is the one sum in the app that is not in złoty**, and it
is built by converting each row INTO the account's currency (`accountMinor`)
before adding. Summing the raw `amountMinor` is what made a euro account read
`-100,00 €` for a 100 zł purchase and then `-438,55 zł` beside it — four times
the money. A cross-currency transfer's two legs carry different figures
(`accountMinor` and `transferAccountMinor`) because 100 zł leaving a euro card
arrives in a dollar account as neither 100 nor the euro amount.

Because the account balance is then valued in złoty at **one** rate, it can sit a
grosz off the per-row sum: 100 zł spent from a euro card is 22,80 € in the
account and 99,99 zł valued back. That is the cost of a position being worth what
it is worth today rather than what each row cost on its day.

**A missing rate is null, never zero.** `SUM` skips nulls, so a currency whose
rates have not synced yet degrades to the account simply not being counted —
the behaviour before conversion existed. It still shows its own balance on the
Overview strip, so the money is visible; it is just not claimed to be złoty.
Counting euro cents as grosze would overstate a total with nothing on screen
admitting it.

**Which unit each figure is printed in** follows one rule: anything that is a
total is złoty, anything that is one entry or one account's position may be its
own currency.

- **Totals** — Overview, Bilans, Budget, the ledger's month figure — złoty,
  always. `Money.formatWithCurrency` takes no currency so it cannot be handed
  one.
- **The Overview account strip** leads with the account's own money and puts the
  złoty value in brackets after it, on **one line**: `-15,00 € (-65,78 zł)`. A
  tile is one account's position, and "how many euro have I got" is what the
  strip is opened to answer; the złoty figure beside it is what makes the strip
  visibly the thing Bilans adds up. One line, because a second one made exactly
  one tile in the strip taller than its neighbours.
- **A ledger row** shows what was entered with its symbol, and the same money in
  the unit the row is read *against* underneath — złoty for a foreign row. For a
  **złoty row on a foreign account** it is the account's currency instead, with
  złoty still leading: `-100,00 zł` over `-22,80 €`, because 100 zł paid from a
  euro card is złoty, and a bare "100,00" in a list of euro rows reads as euro.
- **A złoty row on a złoty account** carries "zł" and no second figure. It used
  to carry neither, on the rule that only the exceptions are marked — which
  reads well until one column holds a marked figure and four unmarked ones, and
  the reader has to remember which is which.
- **The keypad** follows the entry's currency, which starts as the chosen
  account's; that is the unit the figure being typed is in, and the symbol
  beside it is the control that changes it. The save button in the bottom bar
  has no room for a figure, so the edit sheet's is the one that still carries
  one — in that entry's unit.

Both rules come from `Money.accountStripFigure` and `Money.ledgerRowFigure`, so
each is stated once and the tests call the same function the screen does. The
third figure — a row's amount in its account's currency — is
`ledger_pln.accountMinor`, converted **through złoty**, since that is the only
base `fx_rates` is keyed on. Nothing sums it; it exists to be printed on one
row.

`budgets.ts` carries a **second** implementation of the same sum, for the alert
the server sends. It converts too, with integer division matching the view
rather than `convertMinor`'s rounding, so the notification and the screen agree
to the grosz.

All nine are two-decimal currencies in ISO 4217. That is what lets
`amount_minor` keep meaning "hundredths of the unit" everywhere with no
per-currency minor-unit handling, so **a currency does not go on the rated list
without checking it** — a rate table carrying JPY is refused rather than
stored. There is no kuna: Croatia adopted the euro in January 2023.

The same assumption is what a hand-added currency inherits, and the one thing
Settings cannot check: a household typing in JPY or HUF-as-used would be out by
a factor of a hundred on every amount in it. The server validates the **shape**
of a code (three capitals, `isCurrencyCode`) and not a list, deliberately —
refusing an unknown code would mean an account that cannot be pushed at all,
and the thing that was being guarded against is now visible on both ends.

### Creating a household

There is no endpoint that creates a household — enrolment consumes an invite, it
does not bootstrap. Use the script, which seeds the default categories and
accounts and mints the first invite code in one go:

```sh
node scripts/new-household.mjs "Dom"            # Polish seed names
node scripts/new-household.mjs "Home" --lang en  # English seed names
```

`--lang` picks the language of the SEED ROWS only, and only once. Category and
account names are data that syncs to every device; the in-app language picker
changes the interface around them, not the names themselves. That is deliberate
— the family renames these anyway, and a rename must not be undone by somebody
else switching language.

It prints the `household_id` and an invite code valid for 24 hours. Type that
code into the app's onboarding screen. After that, any enrolled phone can mint
further invites from Settings.

## Android

The server's own config is ignored too, for the same reason: a function's id is
also its hostname, so committing `server/telnyx.toml` publishes the address of
the deployment. Copy the template and fill in your identifiers:

```sh
cp server/telnyx.toml.example server/telnyx.toml
```

Leave the `[edge_compute]` block out to have `telnyx-edge ship` create a new
function and write the block back; keep it to redeploy that same function.

Set the backend address in an ignored `android/backend.properties` file:

```properties
apiUrl=https://your-backend.example.com
```

Alternatively, export `MONYX_API_URL`; it takes precedence over the file and
works for CI builds too. A missing or invalid URL stops the build with a setup
error. Use HTTPS, without credentials, query parameters or a fragment; trailing
slashes are removed. The address is compiled into the APK, so changing it requires
a rebuild. Keeping it outside Git does not make it a secret on an installed phone.

The deployed smoke test also requires `MONYX_API_URL` or an explicit `--url`:

```sh
node scripts/smoke-test.mjs <invite_code> --url https://your-backend.example.com
```

This test enrolls devices and writes test data; use a test household.

```sh
cd android
./gradlew assembleDebug     # use the wrapper: it pins Gradle 8.11.1, and
                            # AGP 8.7.3 does not support Gradle 9
./gradlew assembleRelease   # signed, R8-minified, shrinkResources on
```

Debug builds carry `applicationIdSuffix ".debug"` so a debug and a release build
coexist on one phone. Without it the eventual release install fails with
`INSTALL_FAILED_UPDATE_INCOMPATIBLE`, and the only way through is an uninstall
that destroys local data.

The version is semver. `versionName` is `-PmonyxVersion`, which the release
script passes, or else the newest `v*` tag, or else `0.0.0`. `versionCode` is
derived from it as `major * 1_000_000 + minor * 1_000 + patch`. **Android refuses
any APK whose versionCode is lower than the installed one**, so a bad release
cannot be rolled back without an uninstall. Settings shows the version, so
"which build do you have?" is answerable over the phone.

### Publishing an update

```sh
node scripts/release.mjs --bump patch --note "Po zapisaniu otwiera się lista transakcji."
node scripts/release.mjs --bump minor --notes-file notes.txt --dry-run   # every check, no upload
node scripts/release.mjs --version 2.0.0 --notes-file notes.txt --skip-build  # reuse the built APK
node --test scripts/*.test.mjs   # the version, notes and pruning rules
```

Needs `TELNYX_API_KEY`, or a `~/.telnyx-edge/config.toml` from `telnyx-edge
login`; `--db` names a database other than `monyx`.

`--bump major|minor|patch` counts from the newest published release; `--version`
names the version outright. Each `--note`, or each line of `--notes-file`, is one
bullet in the update dialog.

Builds the release, checks it is signed with the release certificate, uploads it
to the private `monyx-releases` bucket, reads it back and compares sha256, and
only then writes the `app_releases` row. Then it tags the commit `v<version>`
(push the tag yourself) and deletes every APK from the bucket except this release
and the one before it. Installed release builds offer it on their next launch;
Settings › Advanced can check on demand. **The tree must be committed first**,
because the tag has to describe what shipped. A version at or below the latest
published one is refused, because no phone could install it. Withdraw a release
by deleting its row. Phones not yet updated are then offered the previous
release, whose APK is still in the bucket. See ADRs
[0020](docs/decisions/0020-the-app-updates-itself-and-asks-first.md) and
[0021](docs/decisions/0021-releases-are-semver-and-the-bucket-keeps-two.md).

### The release keystore

`android/keystore.properties` (git-ignored) points at `~/.monyx/monyx-release.jks`.

The release script pins that certificate's SHA-256 (`RELEASE_CERT_SHA256` in
`scripts/release.mjs`) and refuses to publish anything signed with another key,
so rotating the keystore means editing that constant in the same commit.

**Back up both the keystore and its password somewhere that survives a laptop
dying.** Android refuses an update signed with a different key than the installed
build. Losing the keystore means every phone must uninstall and reinstall,
losing anything not yet synced.

## Languages

English is the source and the default (`res/values/`); Polish is a translation
(`res/values-pl/`). Settings › Language offers System default, English, Polski.

Adding a language means three places, and missing any one of them fails quietly
in a different way:

1. `res/values-<tag>/strings.xml` — miss it and the language cannot be shown.
2. `res/xml/locales_config.xml` — miss it and Android's own per-app language
   list will not offer it.
3. `Locales.SUPPORTED` in `android/app/src/main/java/com/monyx/Locales.kt` —
   miss it and the in-app picker will not list it.

Selection goes through `AppCompatDelegate.setApplicationLocales`, not a
preference of our own. On API 33+ that forwards to the framework `LocaleManager`
so the choice also appears in system settings; below 33 AppCompat stores it
itself, which is what the `autoStoreLocales` meta-data in the manifest switches
on. This is why `MainActivity` is an `AppCompatActivity` and the XML theme
parent is an AppCompat one — a plain `ComponentActivity` would store the
preference and then ignore it.

**Money and dates follow the interface language; the reporting currency and the
timezone do not.** Polish prints `5 127,00 zł` (non-breaking space, comma
decimal), English `5,127.00 zł`. But złoty is złoty in both, and `Dates.ZONE`
stays `Europe/Warsaw` because that is where the household lives, not what it
reads. An individual account may be denominated in another currency, which is a
property of that account and not of the language — see **Currencies and
exchange rates**.
The formatters in `Money.kt` are cached against the locale that built them
rather than held in a `val`: switching language does not restart the process,
and a formatter built at class-init would keep printing the old language.

## Scheduling and backup

Nothing in this repository runs on a schedule. `POST /cron/daily` exists and is
guarded by the `CRON_SECRET` secret; it sweeps the budget alerts the push path
cannot see — a month boundary, a limit revised downward, a delivery that failed
while a phone was offline. Something outside the function has to call it, and
today nothing does.

The same route then refreshes the exchange rates, backfilling from the last date
stored so an outage leaves no gap for a transaction to convert inside. It is
capped at 30 days and runs inside a `try`: rates are a day of arithmetic that
catches up tomorrow, and a failure there must not make the run look broken or
leave the alert sweep unreported. The response reports each part separately.

**Rates do not depend on this route.** `GET /rates` refreshes before answering,
and the phone calls it on every sync — app open, after a local write, hourly —
so rates arrive without anything driving the cron. That is deliberate: rates
written only by a schedule nobody runs are no rates at all. The cron still
refreshes them when it is called, through the same `ensureRatesCurrent`.

NBP is read through its **range** endpoint, one request per 93 days, which is
what makes backfill affordable: the first refresh reaches two years back in
eight requests, so a household adding a euro account today can convert the
history it already has.

Backups are manual for a harder reason: `sqldb export` is CLI-only, with no REST
equivalent, so the function cannot dump its own database.

```sh
telnyx-edge storage sqldb export monyx --remote --output monyx-$(date -u +%Y%m%d).sql
curl -X POST "$MONYX_API_URL/cron/daily" \
  -H "x-cron-secret: $CRON_SECRET" -H 'content-type: application/json' \
  -d "{\"last_backup_at\": $(date -u +%s)000}"
```

Reporting `last_backup_at` is what makes a missed backup visible: the app reads
it and Settings warns when it is more than three days old. An invisible backup
is not a backup.

**Do not treat the phones as the backup.** `epoch` and the `households` row live
on the server, so if the database is lost no phone can authenticate to re-upload
its replica. The data survives locally, but recovery means seeding a fresh
household and re-enrolling every device by hand.

## Voice

Two different things share the word, and they do not touch each other. **Adding
by voice happens on the phone**, on-device, with no network and no Telnyx route
of any kind. **Asking about the month happens over the line**, through the call
button, and that path only ever reads.

### Adding by voice — on the phone

Hold the Add tab in the bottom bar until it buzzes, then say "dodaj 200 na
transport" or "add 200 to Transport". The row is written and a sheet shows what
it wrote — amount, category, account, day and note — with every field a tap into
the editor, and **Anuluj** takes it back. No sentence names an account: a spoken
row lands on the household's default, the same account the keypad opens on, and
changing it is a tap on the sheet or on the row afterwards. Corrections can be spoken too: "ma być
250", "zmień kategorię na zakupy".

Whatever is left once the amount, the date and the category have claimed their
words becomes the note: "150 zł na zakupy w Biedronce" files 150,00 under Zakupy
spożywcze with the note *Biedronka*.

**The transaction never leaves the phone to be understood.** Speech is Android's
own `SpeechRecognizer`, asked to prefer the on-device pack; the parse is a few
hundred lines of Kotlin in `android/app/src/main/java/com/monyx/voice/`, pure
and unit-tested on the JVM. It works with the phone in flight mode.

One thing does leave: after the row is saved, the transcript is sent to
`POST /voice/note` to see whether the note could be written better. It is worth
being plain about the price — a sentence the household said out loud goes to a
third party, it is billed per call, and it does nothing offline. What makes it
acceptable is that it is not in the add path at all: the row is written and the
summary is on screen before the call is made, the answer is used only if it
arrives while that sheet is still open, and a phone with no signal gets the note
its own rules wrote.
[ADR 0019](docs/decisions/0019-the-microphone-is-the-phones-not-the-lines.md)
argues all of it, including the on-device model that was built first and set
aside because it needed a multi-gigabyte download.

What it cannot finish, it does not write: a sentence with an amount but no
category opens the keypad with the amount already in it, and two transactions in
one breath are refused rather than blended into one wrong row. A tie between two
category names is a refusal rather than a guess, because a wrong row syncs to
everybody. A phone with no recognition service simply has no gesture.

`RECORD_AUDIO` is asked for on the first long press and never before it, which
is the one deliberate exception to the rule in `NotificationPermission.kt` that
forbids a permission dialog in the add path. The keypad path is untouched.

### Asking about the month — over the line

The household can be asked about over the phone. The assistant itself — model,
voice, transcription, instructions, and the number it answers — is configuration
held on Telnyx AI Assistants and is not in this repository. What is here is the
only part it cannot do alone: two read-only routes, because `env.DB` is bound to
the function and there is no public SQL API.

| Route | When | Returns |
|---|---|---|
| `POST /voice/context?t=…` | call setup | one XML snapshot of the month, straight into the prompt |
| `POST /voice/digest` | mid-call | the same snapshot again |
| `POST /voice/note` | after a voice entry saves | a better note for it, or nothing |

The third is not part of the assistant at all — it belongs to voice entry on the
phone, carries a device session rather than a shared secret, and touches no
database. It is listed here because it is the other place this codebase sends
text to a model.

**The allowlist is the only gate.** Caller ID is not a credential, so a spoofed
number reaches the household's finances. That is a deliberate trade and
[ADR 0018](docs/decisions/0018-the-assistant-gets-a-window-not-a-key.md) argues
it: a PIN and a preload are mutually exclusive, because a secret placed in a
prompt cannot be withdrawn from it, and the preload is what makes the first
question of a call cost nothing.

Three secrets, none of them in this repository:

- `VOICE_ALLOWLIST` — JSON `[{msisdn, household_id, name}]`. Who may call and
  which household they reach. A secret rather than a table because phone numbers
  are personal data. It fails closed: a value that will not parse admits nobody.
- `VOICE_CONTEXT_TOKEN` — travels in the call-setup URL, which is the only place
  the assistant's webhook field allows a secret.
- `VOICE_TOOL_SECRET` — the `x-voice-secret` header on the tool webhook, held on
  the Telnyx side as an integration secret.

`POST /voice/note` needs no secret of its own. It reaches the model through
`env.TELNYX`, the client the `[telnyx]` binding in `telnyx.toml` puts on the
environment; the runtime's auth proxy substitutes the real bearer as the request
leaves the pod, so the function is authenticated as itself and there is no
account-wide key anywhere in this repository, in a secret store, or in memory.
Nothing to rotate and nothing to leak. Absent the binding, the route answers
"keep the note you have" and nothing breaks.

Two of the three routes are `SELECT`-only and stayed that way when adding by
voice was built. The third, `POST /voice/note`, is stronger still: it has no
database binding at all, because it is a text transform, and a test fails if a
database import ever appears in it. What ADR 0018 left open — a
server-side write, which needs a `created_by` member with no device — is still
open, and is now unnecessary. See
[ADR 0019](docs/decisions/0019-the-microphone-is-the-phones-not-the-lines.md).

**The app has a call button** — a floating action button, bottom right, in
Telnyx green, on every tab but the keypad, where the lower half of the screen is
the keys and the category grid and a circle floating over either is a mis-tap. It is a different feature from the one above: it asks about the
month, and it does not write to it.

It fires `ACTION_DIAL` rather than `ACTION_CALL`: dialling fills the number in
and lets the person press call themselves, where calling would need the
`CALL_PHONE` permission to place an outgoing call from under their thumb, to
save one tap. The number comes from `BuildConfig.ASSISTANT_NUMBER`, read from an
untracked `android/voice.properties`:

```properties
assistantNumber=+00000000000
```

Absent, the constant is empty and the button hides itself, so a clean checkout
builds and simply has no call button rather than one that dials nowhere. A phone
number is personal data and does not belong in the repository, which is the same
reason `VOICE_ALLOWLIST` is a secret.

To check the routes are alive without placing a call:

```sh
curl -s -o /dev/null -w '%{http_code}\n' -X POST "$MONYX_API_URL/voice/context?t=wrong" \
  -H 'content-type: application/json' -d '{}'          # expect 401
curl -s -X POST "$MONYX_API_URL/voice/digest" \
  -H "x-voice-secret: $VOICE_TOOL_SECRET" -H 'content-type: application/json' \
  -d '{"ticket":"nope"}'                                # expect session_expired
```

## Restore runbook

The middle step is why `epoch` exists. Skipping it is worse than not restoring
at all: `next_seq` rewinds below every device's cursor, all four phones pull
nothing forever, and the household silently splits into four divergent
single-user apps while every screen still looks perfectly normal.

1. **Restore the export.** A SQL script over `execute --remote --file` is capped
   at roughly 4 MiB, so split a large dump into chunks:
   ```sh
   node scripts/restore.mjs backups/monyx-YYYYMMDD.sql
   ```
2. **Bump the epoch.** Every device notices on its next pull, resets its cursor
   and re-pulls from scratch.
   ```sh
   telnyx-edge storage sqldb execute monyx --remote \
     --command "UPDATE households SET epoch = epoch + 1 WHERE id = ?" --param <household_id>
   ```
3. **Ask ONE recently-online phone** to tap *Re-upload everything* /
   *Wyślij wszystko ponownie* in Settings. Whatever the restore lost is still on the phones; this is what sends
   it back. One phone covers everything — asking all four means four times the
   pushes serialising on the same `households` row and every phone then pulling
   four redundant copies of every row. Ask a second phone only if rows are still
   missing.

Test this with two phones already syncing, against a realistically sized dump —
not ten rows against a fresh install. The `epoch` failure only appears when live
cursors exist, and the 4 MiB ceiling only appears at real size.

## What is deliberately not here

No debts or savings goals, no bank integration, no Excel export, no iOS, no
web.

"No multiple currencies" was on this list until 2026-10-05. It was removed
deliberately rather than quietly: an account may hold any currency — nine of
them convert — while the currency the app *reports* in is still złoty and still
not configurable. ADR 0022 records what was decided and what it costs.
