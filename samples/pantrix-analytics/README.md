# Pantrix analytics sample

An app that connects Pantrix's UI events to an analytics product. Its one screen is a checkout, and beside it a panel
that shows what the product hears: the connector's log and the JSON of the last batch it sent.

Pantrix's components report what the user does as `PantrixUiEvent`s, to the `PantrixAnalytics` the theme is given.
What reaches a product, under which name, when and with what, is the app's decision. This sample makes those decisions
in one class, `ProductAnalytics`, and tests each of them. No analytics product is a dependency: a `Transport` hands the
batches over, and the sample's own, `LogTransport`, writes them out as the JSON a product's servers would receive.
The analytics guide of Pantrix UI's Compose Multiplatform library (`docs/guide/analytics/ANALYTICS_GUIDE.md`, in
Turkish) lists every component's events, and shows where the calls of Firebase, Amplitude and PostHog go.

## Running it

```bash
./gradlew :samples:pantrix-analytics:app:installDebug
```

Turn on the analytics consent, change the order, type a promo code and pay: the log shows each event as the product
receives it, and the batch goes when five events wait, after ten seconds, or with "Send now". Turn the network off to
see a send fail and be tried again.

## Layout

| Path | What it is |
| :--- | :--- |
| [`shared`](./shared/src) | The connector, the tracking plan, the screen and their tests; the demo's analytics page runs them too |
| [`app`](./app) | The app: an activity around `AnalyticsSampleApp()` |

In `shared/src/main`:

| File | What it decides |
| :--- | :--- |
| `TrackingPlan.kt` | Which events the product hears under a name of its own, and with which values; every other event is the generic `ui_interaction` |
| `CheckoutPlan.kt` | The checkout's plan: five events, each told by the tag of the component that reports it |
| `ProductAnalytics.kt` | Consent, the queue, batches, the timer, `flush()` and the try again |
| `SendPolicy.kt` | How many events go in a batch, how long one waits, how many are kept, how long a try again waits |
| `Transport.kt`, `LogTransport.kt` | What hands a batch to the product; the sample's own writes it as JSON |
| `SampleScreen.kt`, `AnalyticsSampleApp.kt` | The checkout, the panel beside it, and the app that wires them to the connector |

## The decisions

- **Names.** A Pantrix event the plan names, by its component's automation tag and its action, goes under the plan's
  name with the values the plan keeps. Any other goes as `ui_interaction`, with the component, the action, the screen,
  the tag built from a key, and of its values only Pantrix's own words and numbers.
- **Personal data.** Text the user types is never in a Pantrix event; the library holds that promise with a test over
  every component that takes text. A key the app gave a component, such as a table's row, reaches the product only
  where the plan says it is no personal data. A tag built from where a component is called never does.
- **Consent.** Nothing is collected until the user says yes. When they take it back, what waits is dropped.
- **When.** `track` stamps the event with the connector's clock, queues it and returns, on the UI thread. A batch goes
  when it is full, when its first event has waited long enough, and when the app calls `flush()`, as it does when it
  goes into the background. The send runs off the UI thread, one batch at a time, and nothing wakes while nothing
  waits.
- **Offline.** The events wait, the oldest dropped past what is kept. A send that failed is tried again after a
  second, then after twice as long each time, up to five minutes, and the events reach the product in the order they
  happened.
- **Release builds.** The app is themed with `TestTagPolicy.Off`: Pantrix puts no tags in the semantics tree, and its
  components' events still carry their tags, so the plan still tells them apart.

## Tests

```bash
./gradlew :samples:pantrix-analytics:shared:testDebugUnitTest
```

They run on Robolectric. `ProductAnalyticsTest` holds the connector's decisions, one to a test, on the test's own
time; `TrackingPlanTest` holds the plan's; `SampleScreenTest` presses the checkout's components and checks what reaches
the product, and that the promo code typed is in nothing that is sent.

The sample is not published: it takes the library as project dependencies.
