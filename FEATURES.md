# Stepcast — Feature Reference

The complete, organized map of what Stepcast does, one section per area of
the app. **This is a living document**: every shipped feature change adds,
amends, or removes an entry here in the same commit (or at latest the same
session) — see the maintenance note at the bottom.

Companion docs: [README.md](README.md) (stack, building, status),
[AUTOMATION.md](AUTOMATION.md) (broadcast commands + Tasker/adb recipes),
[TESTING.md](TESTING.md) (device checklist),
[ENGINEERING_NOTES.md](ENGINEERING_NOTES.md) (hard-won implementation
lessons), [PLAY_READINESS.md](PLAY_READINESS.md) (Play Store runbook).

---

## Navigation & app shell

- **Two-tab bottom navigation**: Library and Up Next (a side navigation
  rail instead on tablets, unfolded foldables and wide landscape). Child screens
  (Downloads, History, SmartPlay editor → Up Next; everything else →
  Library) keep their owning tab highlighted, so the bar always shows
  where you are.
- **Full-screen player as an in-scaffold overlay** — the bottom nav stays
  visible and tappable underneath; back, swipe-down anywhere on the player
  (a pull-down past the top of its content), the grab handle, or a nav tap
  dismisses it.
- **Mini player pill** above the nav bar: artwork, title, progress ring,
  back/play/forward/Done transport; tap or swipe up to expand. Survives
  force-close: the interrupted episode returns as a paused pill.
- Screen transitions animate (fade + slight vertical slide); tab switches
  preserve each tab's scroll position; re-tapping the current tab returns
  to its root.
- **First run**: an empty Library offers **Find shows** (→ Search) and
  **Import from another app** (→ Settings) buttons.

## Library

- **Grid of artwork tiles** (or a compact-list layout, toggleable in
  Settings) grouped by category, with collapsible sections (chevron
  collapses; tapping the header opens the merged category view).
- **Sort within each category**: alphabetical (default) or, via a
  Settings toggle, by each show's most recent episode — the order
  reshuffles as new episodes arrive rather than staying fixed.
- **Categories** are real multi-membership: a podcast can live in any
  number of categories (multi-select chips in podcast settings) and
  appears under each; uncategorized shows gather under "Other podcasts".
  Categories can be renamed, deleted, and reordered; refresh timing
  lives on shows (see Feeds & refresh).
- **New episodes card** at the top whenever the inbox is non-empty (see
  Inbox).
- **Continue listening** row: half-listened episodes, most recently
  listened first, with progress bars; one tap resumes.
- A one-time, explained prompt for notification permission once the
  library has shows (never a cold prompt on first launch).
- **Needs attention** — an automatic error-tinted section at the very
  bottom listing feeds whose refresh has failed 3+ times in a row (they
  also stay in their normal categories). Failing feeds carry a badge on
  their tile/row everywhere.
- Optional **per-category refresh buttons** on section headers (Settings
  toggle), with an in-flight spinner.
- Header icons: **search** (one surface for library search, Discover,
  RSS URLs, and add-local-folder), refresh-all, Settings.
- **Multi-select** (long-press tiles) for bulk category assignment.
- **Unified search** (the header search icon): one always-live field over
  two tabs — **Library** (default; shows and episodes as you type — episode
  titles first, then **matches in show notes**, full episode-row actions) and **Discover** (directory search as you type,
  top charts while the field is empty). A pasted RSS URL surfaces an
  "open feed preview" row; add-local-folder sits under the field whenever
  it's blank; a no-match library search offers Discover one tap away.

## Discover & subscribing

- **Discover** (the unified search's second tab): your country's top
  charts until you type; directory search as you type (Apple, plus
  Podcast Index when the build has an API key), or paste an RSS URL.
- **Preview before subscribing**: tapping any result (or a pasted URL)
  opens a preview — artwork, author, expandable description, the 30
  latest episodes — and every episode **streams right there without
  subscribing** (a sentinel media item plays through the normal service,
  pill and full player included).
- **Subscribe is an explicit button**; after subscribing, a prompt offers
  category placement (existing chips or a new name).
- **Already-subscribed detection** by normalized URL (scheme/slash/case
  insensitive) with a title fallback, so directory URLs that differ from
  your original subscription still show **Open in Library** instead of
  Subscribe. Subscribing to an equivalent URL refreshes rather than
  duplicating.
- Share-target and `podcast://`/`feed://` scheme intents land in Discover
  with the URL prefilled.
- **SoundCloud artists**: paste or share a SoundCloud artist link (their
  profile, one of their tracks, or an `on.soundcloud.com` share link) and
  it opens as that artist's public podcast feed — preview, subscribe,
  download and sync like any show. SoundCloud only includes the tracks an
  artist opted into RSS (often their mixes/shows, sometimes none); an
  empty feed says so instead of showing a blank show.
- **Local-folder virtual podcasts**: point Stepcast at a folder of audio
  files (Search → Add local folder); it becomes a subscription whose
  refresh rescans the folder. Episode duration AND embedded artwork are
  read from each file's metadata (existing libraries backfill on the next
  rescan); the folder itself takes the first embedded art found, and a
  folder glyph stands in wherever a local feed has no art at all.

## New-episodes inbox

- Everything published in the **last 14 days**, unplayed and uncleared,
  across all subscriptions, newest first — the "what's new since I last
  looked?" surface, opened from the Library's count card.
- Full episode rows: swipe actions, queue, download, play, details.
- **Remove from New** per episode; **Clear all** with undo. Playing or
  marking an episode played clears it naturally. Local-folder files are
  excluded.

## Playback & player

- **Full player**: blurred-gradient backdrop, large artwork with a
  progress border, tappable title (show notes), show-name link (jumps to
  the podcast), chapter row, scrubber with drag preview, transport
  (previous / seek-back / play-pause / seek-forward / next) with haptics.
- **Utility row**: playback speed (per-show, see below), intro/outro
  skips, sleep timer, transcript (when available), **Cast** (when a Cast
  device is on the network), **bookmarks**, share-at-timestamp.
- **Bookmarks**: mark the current moment with an optional note; the
  episode's bookmarks list in the same dialog — tap to jump back, delete.
  Included in backups.
- **Chromecast**: casting hands the queue and position to the TV/speaker
  (episodes stream from their original URLs; local-folder files can't be
  cast); disconnecting brings playback back to the phone where the TV left
  off. Notification, widgets and the app follow the switch.
- **Streaming**: already-streamed audio is cached (150 MB, LRU) so seeking
  back doesn't re-download; a 3-minute buffer rides out dead zones.
- **Volume boost** (Settings → Playback, 0–10 dB) for quiet shows.
- **Chapters**: Podlove Simple Chapters, Podcasting 2.0 JSON chapters, and
  synthetic chapters mined from timestamped tracklists in show notes;
  tick marks on the scrubber, current-chapter title, prev/next chapter,
  tappable chapter list, and **auto ad-chapter skip** (titles matching
  sponsor/ad/promo; each skipped once so you can scrub back on purpose).
- **Transcripts (Podcasting 2.0)**: WebVTT, SRT, Podcast Index JSON, and
  plain text. Follow-along highlight tracks playback; tapping a timed cue
  seeks there. Feeds that add transcripts later backfill on refresh.
- **Per-show playback speed**: the player's speed dialog saves to the
  current show (like the skips dialog); a global default speed lives in
  Settings and applies to shows without an override.
- **Intro/outro skips** per show: intro skip raises the start position on
  the next episode start; outro skip jumps to the end (completing the
  episode) when the tail is reached.
- **Ad jump** per show: a SECOND forward button sized to that show's
  mid-roll ad length (90 s here, 2 min there), separate from the global
  seek-forward. Configured in the skips dialog / podcast settings; appears
  as a "+90s" chip under the player transport and as an extra media-
  notification button, both only for shows that set one.
- **Trim silence** (ExoPlayer skipSilenceEnabled, Settings toggle).
- **Sleep timer**: minutes presets or end-of-episode (stops exactly at the
  episode boundary — the next one never starts), volume fade-out in
  the final stretch, **shake to add 10 minutes**, live countdown badge.
- **Resume logic**: positions persist continuously; a saved position in
  the last 15 s restarts from 0 instead of "instant-completing"; position
  restore is raised past the intro skip.
- **Done button** (pill, notification, queue strip): mark played + delete
  download + advance.
- Configurable seek-back/seek-forward increments (Settings).

## Up Next (queue) & SmartPlays

- **Queue screen**: drag reorder with haptics and edge auto-scroll,
  remove-with-undo, tap to play, long-press menu (details, go to podcast,
  mark played, download/retry/cancel/delete download, move to front/end,
  remove episodes before/after — removals undoable). A small status icon
  (progress ring, downloaded check, or failed mark) shows next to the
  show name.
- **Clear queue** button with undo.
- **Bottom-up mode** ("Next episode at the bottom"): the whole queue
  anchors to the bottom edge, the now-playing strip sits in-list, and the
  SmartPlay strip follows to the bottom.
- Queue summary line: episode count + remaining time.
- The queue mirrors into the player timeline, so notification/Bluetooth
  next-prev work everywhere; edits apply live.
- Optional **keep playing when the queue ends** (continues the current
  show's next unplayed episode).
- **SmartPlays**: ordered rule lists (scope: all podcasts / a category /
  one show; per-rule count, sort, downloaded-only, include-played) that
  fill the queue and start playing. Per-rule live "N match now"
  diagnostics with plain-language explanations when a rule matches
  nothing. Reorderable strip; starting one over a non-empty queue offers
  **undo**. With streaming off, the first already-downloaded match becomes
  the head (instead of silently downloading and playing nothing); if no
  match is downloaded yet, the queue is left alone and the first episode
  starts downloading with a snackbar saying so. Starting a SmartPlay
  **resumes a half-listened head where it left off** (widget and in-app
  paths alike) and **never splices the previously-playing episode into
  the new playlist** — its position is saved, so switching back resumes
  it. A start that collides with something else holding the audio (an
  alarm, a call, navigation) **retries for about 30 seconds** instead of
  leaving a filled queue that never plays — but never over a pause you
  pressed yourself.
- **Stations**: a SmartPlay flagged as a Station keeps refilling the queue
  from its rules whenever it runs low — service-side, so it works with
  the app process dead. Any manual play ends the station.
- Pinnable **launcher shortcuts** per SmartPlay, and a home-screen
  SmartPlays widget — both start playback without opening the app.

## Downloads & storage

- **Auto-download** the newest N unplayed per show (global default +
  per-show override), auto-delete played downloads, max-age pruning,
  per-show episode caps.
- **Downloads screen** (from the Up Next header, with a live count badge):
  Downloading (progress bars), Waiting (honest reasons — "Waiting for
  Wi-Fi" vs "Waiting for a download slot"), Failed (attempt counts).
- **Wi-Fi-only gate** with a one-shot **"Use mobile data (N)"** override
  that leaves the global setting alone. When Wi-Fi-only is on, an episode's
  overflow menu also offers a per-episode **"Download now (mobile data)"**
  action for a single download or retry.
- **Resumable downloads**: an interrupted download (lost signal, the OS
  stopping a long background download) resumes where it stopped instead
  of starting over (`Range` + `If-Range`, so a changed file restarts
  cleanly); attempts that make progress keep retrying. Tapped downloads
  start right away (expedited work on Android 12+); a download that won't
  fit (keeping 200 MB free) fails up front. Progress shows as an ordinary
  notification (no foreground service).
- Per-row and bulk retry / dismiss / cancel; **auto-retry gives up after
  3 failed attempts** so dead enclosures stop reappearing; manual retry
  always allowed; orphaned in-flight downloads recover on app start.
- **Stream-when-not-downloaded** toggle: off = tapping an undownloaded
  episode downloads instead of streaming.
- **Storage dashboard** (Settings): downloaded footprint per show,
  one-tap per-show cleanup.
- **Total download storage limit** (GB, all shows together, 0 = none).
  It governs **automatic** downloads only: played downloads are removed
  first to make room, then automatic downloads pause (the episode stays
  "not downloaded", not failed). Episodes you download yourself always go
  ahead. The Downloads screen says when automatic downloads are paused,
  with the numbers.
- **Storage planner** (Settings, and from that Downloads notice): what
  downloads use now, what every show's "keep newest N" rule plans in
  total versus the limit, and one-tap suggestions from listening history —
  stop auto-downloading shows not heard in 60 days, or keep only about as
  many as you finished in the last 30 days — and the reverse: **turn
  auto-download on** for a show you've been finishing (3+ in 30 days,
  played in the last 3 weeks) but have set to manual, at about its pace,
  only while it fits in the limit. Each shows the space it frees now, saves
  for good, or adds. Applying removes the surplus
  unplayed downloads, never anything in Up Next, half-listened or
  favorited. **Store downloads on SD card** (new
  downloads; falls back to phone storage if the card is gone).
- **Artwork works offline**: show and episode art is kept on disk (up to
  300 MB) and used without re-checking the network, and every downloaded
  episode saves its art too — so airplane mode still shows artwork.

## Feed health & maintenance

- **Dead-feed detector**: consecutive refresh failures tracked per feed;
  3+ shows a badge everywhere, a warning line on the podcast screen, and
  membership in the Library's **Needs attention** section.
- **Replacement-feed repair**: from a failing show's screen, "Find a
  replacement feed…" opens a directory search prefilled with the show's
  title (editable). Results show author + feed host; the current dead URL
  is marked and disabled. Picking one **repoints the subscription** —
  validated by fetching the new feed first, episodes/history/downloads
  kept, new episodes merged by guid, failure count reset — with a guard
  against URLs another subscription already uses.
- **Last refreshed** relative timestamp on every podcast screen.
- **Moved feeds follow automatically**: a permanent redirect or the feed's
  own `<itunes:new-feed-url>` updates the subscription URL (never onto one
  another show already uses).
- **Conditional refresh**: unchanged feeds answer "not modified" and are
  skipped entirely — far less data and battery on big libraries.
- **Hidden diagnostics**: long-press the Settings footer for counts,
  stalest feeds, widget state, active station, crash-file presence — plus
  a **Share journal** button for the playback journal: every position
  save, played mark, row rekey/prune, and timeline swap with its source —
  plus the full start lifecycle (who requested play, play-when-ready
  flips with their reason, audio-focus suppression, player errors,
  widget/automation/lock-screen tap context, and a 2-second
  "did it actually start?" outcome probe after every SmartPlay). One
  share answers both "my episode started over" and "it queued but never
  played".
- **Crash capture** with a share-report row in Settings.
- **Episode metadata stays fresh**: refresh adopts corrected titles,
  show notes, artwork, durations, and late-added chapters for episodes
  you already have (playback state is never touched).
- **Backup v2**: per-show schedule rules, ad-jump, SmartPlay station
  mode and order, and the checkpoint/quiet-hours settings all
  round-trip; restoring never overwrites settings of shows you already
  have (categories merge additively), and old backups no longer reset
  settings they predate. OPML round-trips categories. Auto-backup keeps
  the previous generation, backs up immediately when enabled, and shows
  when it last succeeded.
- **Episode identity survives feed churn**: when a feed changes an
  episode's guid or enclosure URL (rotating tracking prefixes,
  ad-insertion tokens, CMS migrations), the existing row is rekeyed to
  the new identity instead of duplicated — playback position, played
  state, and downloads survive. Progress-less shadow duplicates from
  before this defense are swept on refresh.

## Feeds & refresh

- **Promise-based scheduling** (Settings → Schedule): no more "every N
  hours". **"Fresh by" checkpoints** (Morning/Midday/Evening/Night, times
  editable, each toggleable) promise new episodes by those clock times;
  **quiet hours** block automatic checks overnight. Every show defaults
  to **Automatic**: fresh by every checkpoint, checked shortly after its
  **inferred release pattern** says it usually drops (learned from its
  publish history — daily/weekdays/weekly + typical time), and at least
  once a day. Power overrides per show: **Hourly**, **Daily at HH:MM**,
  **Weekly at day+time**, or **Manual only** — pinned rules are literal
  and skip checkpoints. The Schedule screen opens with a **"next
  checks" timeline** showing when and why each upcoming check happens.
  Engine-side, an hourly WorkManager tick evaluates the plan and a
  precise one-shot wake-up targets the earliest next promise.
- **Schedule overview** (Settings → Feeds & downloads → Schedule): a
  read-first screen listing every category's refresh cadence (+ member
  count) and every show's download rules (keep count, max age, cap,
  auto-queue) in one place, with the global defaults shown first. Tapping
  a row jumps to the category or podcast screen to edit it.
- Refresh-all button (Library) and per-category/per-show refresh with
  new-episode counts in snackbars; per-show refresh also runs the
  download rules.
- **New-episode notifications** (toggle) from background refresh, with an
  **"only around checkpoints"** option (default on) that batches alerts
  near the Fresh-by times instead of pinging after every check — episodes
  found by off-checkpoint checks are held and announced at the next
  checkpoint (played or dismissed ones drop out). Tapping the alert opens
  the New-episodes inbox.
- Per-show: episode list cap, oldest-first (serials), auto-queue new
  episodes.
- **Podcasting 2.0 / iTunes extras**: season + episode numbers ("S2 E5")
  and Trailer/Bonus labels on rows, the people in an episode in its
  details, and the show's **Support the show** (podcast:funding) link on
  its screen. Full show notes come from `content:encoded` when a feed has
  it.
- Bounded refresh/download concurrency, sized for 300+ feed libraries;
  episode lists page for huge feeds.

## Episodes (rows & details)

- Episode rows everywhere share one component: artwork with played/
  progress border, played/downloading/downloaded/failed markers, date +
  duration, play-next/queued toggle, overflow menu (details, play next,
  add to queue, mark played/unplayed, download / retry / cancel / delete).
- **Swipe actions** on rows, configurable per direction (mark played /
  queue / download / done), with undo snackbars.
- **Episode details dialog**: metadata line, selectable show notes
  (bare-newline tracklists render line-per-entry), Play + Close.
- Multi-select on podcast screens for bulk queue/download.
- "Mark older than…" bulk played (per show and per category), mark-all,
  per-category retention bulk-apply. **Reset all podcasts** button in
  category settings overrides individual podcast retention with the
  category defaults (with confirmation dialog).

## Widgets (Glance)

Six home-screen widgets, all with live playback state and a per-widget
opacity/background setting (including fully transparent):
- **Player** — artwork, title, full transport, horizontal progress bar.
- **Bar** — slim strip; size-responsive (collapses to button-only when
  narrow).
- **Transport** — one row tall, full width: artwork wrapped in a
  progress ring (no room for a separate bar at this height) plus
  seek-back/play-pause/seek-forward; drops the seek pair when narrow.
- **Mini** — artwork tile with play/pause.
- **Play button** — 1x1 play/pause only.
- **SmartPlays** — one-tap SmartPlay starters.

Play/pause works from **lock-screen widgets without unlocking**: the tap
is a broadcast (activity starts are unlock-gated by the lock-screen
host), and starting playback rides the system media-key pipeline — the
same one Bluetooth buttons use. SmartPlay starts from the lock screen
still prompt for unlock (they need more than a media key can say).

## Notifications, lock screen, Auto

- Media-style notification matching the pill: back / play-pause / forward
  + optional **Done** button (Settings toggle, applies instantly; One UI
  pins the 4th button far left — Samsung's layout).
- Lock-screen media card and QS media carousel; **playback resumption**
  from the carousel after process death.
- **Android Auto**: browse tree with Up Next, SmartPlays, categories, and
  all podcasts; **search**; **voice** ("play <show>" = its next unplayed
  episode, a SmartPlay by name, or an episode; "play Stepcast" resumes Up
  Next). Google Assistant on the phone uses the same resolution.
- Download progress notifications on their own low-importance channel.

## Automation & integrations

Broadcast commands under `com.stepcast.app.command.*` (full table +
Tasker/adb recipes in [AUTOMATION.md](AUTOMATION.md)) — opt-in via
Settings → **Allow control from other apps** (off on fresh installs):
PLAY, PAUSE, TOGGLE, NEXT, PREVIOUS, SEEK_BACK, SEEK_FORWARD, DONE,
REFRESH, REFRESH_CATEGORY, START_SMART_PLAY (actually starts playback;
a Station stays active and keeps refilling). Plus share-target and
podcast-scheme URL handling into Discover.

## Data: backup, restore, import, export

- **Stepcast JSON backup/restore**: subscriptions, categories (multi-
  membership), SmartPlays, settings, and **listening state** — played
  flags, positions, favorites, History dates, Up Next order, saved one-off
  episodes, listening stats (format v3). Restore merges and kicks a
  refresh; the listening state is applied as each feed's episodes arrive
  (played wins, a local in-progress position is kept, favorites union).
- **New phone, one tap**: a copy of the library rides along in Google's
  own Auto Backup / device transfer (refreshed daily). An empty Library on
  the new phone offers **Restore library from your previous phone**.
  Device-bound settings (active station, backup-folder grant) are dropped
  when settings arrive from the cloud onto a fresh install.
- **Weekly auto-backup** to a chosen folder (SAF) with "back up now".
- **OPML import** and **nested OPML export** (a feed appears under every
  category it belongs to).
- **BeyondPod .bpbak import**: feeds, categories, per-category refresh
  schedules, SmartPlays, episode caps.
- **Bulk imports don't mass-download.** A newly imported feed's existing
  back-catalog is marked ineligible for auto-download, so an OPML/BeyondPod
  import doesn't kick off hundreds of downloads at once; episodes that
  arrive on later refreshes auto-download normally. (A single subscribe
  from Discover is unchanged — it still fetches the newest episodes.)

## Sync

- **gPodder sync** (Settings → Sync, off by default): gpodder.net or a
  Nextcloud with the gPodder Sync app. Subscriptions and listening progress
  sync hourly and on "Sync now" — compatible with AntennaPod, Kasts and
  other gPodder clients. The first sync only merges (nothing is deleted on
  either side); progress for episodes this phone hasn't fetched yet lands
  when that feed refreshes. Credentials are never in cloud backups.

## Stats & history

- **Listening stats** (Settings): total time listened, time saved by
  speed/silence-trimming, episodes finished, per-show "Most listened",
  resettable.
- **History screen** (from Up Next): finished episodes, replayable.
- **Your year in listening** (Settings → Stats): time listened, episodes
  finished, active days, longest streak, time saved, top shows and a
  month-by-month strip (tracked per day from schema v24 on).

## Appearance

- Material 3 + dynamic color, light/dark/system theme, accent + support
  color pickers (presets or custom color wheel with auto-pairing).
- Stepcast identity: extra-bold titles with a signal-colored period, the
  three-bar "step mark" on section headers and empty states, one Rounded
  icon family.
- **Translation-ready**: every user-visible string lives in resources
  (plurals included); ships English-only.

## Under the hood (summary)

Kotlin, Compose/M3, Room (schema v24, real migrations from v9, exported
schemas + migration tests from v22), media3 MediaSessionService + Cast,
WorkManager, Glance, Coil, OkHttp; minSdk 26 / targetSdk 36. Built exclusively by GitHub Actions (`stepcast-latest`
rolling release, published from main only); JVM unit tests for
parsers/schedule logic plus Robolectric tests for migrations, the RSS
parser, refresh (304/redirects/rekey/restore) and sync. Details
in [README.md](README.md) and [ENGINEERING_NOTES.md](ENGINEERING_NOTES.md).

---

## Maintaining this document

This file is the canonical user-facing feature inventory. When a feature
ships, changes behavior, or is removed, update the matching section in the
same commit. Keep entries short (what it does, where it lives, any
non-obvious behavior); implementation lessons go to ENGINEERING_NOTES.md,
not here.
