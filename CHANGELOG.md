# Changelog

Türkçesi: [CHANGELOG.tr.md](./CHANGELOG.tr.md)

What changed in Pantrix UI Android, for someone who uses the library.

- **Format:** this file follows [Keep a Changelog](https://keepachangelog.com/en/1.1.0/), and the versions follow
  [Semantic Versioning](https://semver.org/spec/v2.0.0.html).
- **Versions:** the library has numbers of its own. Each release says which release of Pantrix UI's Compose
  Multiplatform library it follows the API of (`README.md`, "Versions").
- **Breaking changes:** within 1.x an app that compiles with one version compiles with every later one as it is, as
  [CONTRIBUTING.md](./CONTRIBUTING.md#compatibility) promises. A change that breaks that waits for 2.0.0 and is marked
  **Breaking**.
- **What gets a line:** [CONTRIBUTING.md](./CONTRIBUTING.md#the-changelog) says which changes get one, and how it is
  written.

## [Unreleased]

## [1.1.0] - 2026-12-30

1.1.0 adds what apps built on 1.0.0 asked for, and follows the API of Pantrix UI's Compose Multiplatform library 1.1.0.
A row of a list is a switch or a checkbox as a whole, the share sheet takes files, a data table's rows stand in groups
under headings, and a shortcut can be the character that is typed. The sankey chart, stacked bars, the status tracker,
the list and its detail, the navigation rail, the sidebar, the sheet and the filled text field have finer settings. Half
a date keeps its form from being sent, TalkBack presses each series of a chart, a modal keeps the text size of the page
it opened from, and a Turkish "fi" keeps its dot. An app on 1.0.0 compiles with it as it is, but for a `when` over
`HapticType` with no `else`, which has a new value to name.

The compiled form of these changed, so a library built on Pantrix publishes a version of its own for 1.1.0:
`PantrixDataTable`, `PantrixListItem`, `PantrixSankeyChart` and `PantrixStatusTracker`; the constructors of
`ChartStyle`, `DataTableStyle`, `FilledTextFieldStyle`, `ListDetailScaffoldStyle`, `NavigationRailStyle`, `SheetStyle`,
`SidebarStyle`, `SankeyLink`, `StatusBlock` and `TestShareSheet`; the constructor and the `copy` of
`FilledTextFieldColors` and `SheetColors`; and `PantrixShortcut`'s `keys` and `written`.

### Added

#### Foundation

`com.pantrixui.android:foundation`

- `ShareSheet.share` sends files, a picture among them, with a text beside them, and `ShareSheet.takesFiles` says
  whether the sheet does: Android's chooser does. The library's own provider lends them to the app that is chosen: the
  manifest of `foundation` adds it to the app, as `<the app's id>.com.pantrixui.android.shared`.
- `PantrixShortcut('?')` is a shortcut by the character that is typed, whichever key has it: `PantrixKeycaps` draws it
  on a cap, and `Modifier.onShortcut` runs it where no field types it.
- `HapticType.KeyPress`, for a key of a keyboard the app draws: Android's keyboard tap. An app's own `when` over
  `HapticType` with no `else` has to name it.
- `PantrixStrings.spaceKey`, what the space bar is called on a keycap, and the `strings` of `PantrixShortcut.keys` and
  `written` for it: a Turkish page says "Boşluk".

#### Components

`com.pantrixui.android:components`

- `PantrixSankeyChart` takes `labels`: what each node counts for, after its name, as the `format` of its
  `ChartDataLabels` writes it, such as a share of the whole. Where the two have no room the name is cut short and the
  value kept.
- `SankeyLink.color`, a flow's own colour, for its band and its row in a tooltip, in place of that of the node it
  leaves.
- `PantrixDataTable` takes `rowGroup`, the `DataTableGroup` a row is in: a heading with the group's name and its count
  stands over each run of its rows, across the columns, in the table and in the list a narrow one becomes. `groupHeader`
  draws what the heading holds in place of the two, and `DataTableStyle.groupMinHeight` makes it lower or taller than a
  row.
- `PantrixListItem` takes `supportingLeading`: a tag, a small icon or a dot before its supporting text, in the middle of
  the text's first line. Where the two have no room the text is cut.
- `NavigationRailStyle.indicatorHoldsLabel`, with which the pill of a `PantrixNavigationRail` goes round the icon and
  the label of the current destination, and `indicatorShape` for the pill's shape.
- `FilledTextFieldStyle` has `textWeight` and `placeholderWeight` for the weights of the typed text and of the
  placeholder, and `keepsLabelRaised`, with which the label stays small over an empty field and the placeholder stands
  under it. `FilledTextFieldColors.outline` is an outline at rest.
- `SheetStyle` has `horizontalPadding`, how far the title and the cross stand from a sheet's sides, and
  `closeButtonShape`, with which a side sheet's cross stands in an outlined button. `SheetColors` has `closeContainer`
  and `closeBorder` for that button.
- `PantrixListItem` takes `checked` and `onCheckedChange`: a row that is a switch or a checkbox as a whole
  (`ListItemControl`), turned by a press anywhere on it, one control to TalkBack and in line with the rows that lead on.
  `controlPosition` puts the control at the row's end or its start.
- `StatusBlock.fraction` fills a block of a `PantrixStatusTracker` in part, and `highlighted` draws a line under a range
  of its blocks.
- `ChartStyle.stackGap` parts the parts of a stack of bars.
- `ListDetailScaffoldStyle.besideFrom` is the width class the list and the detail stand side by side from, as
  `SupportingPaneScaffoldStyle` has it: `Medium` for a tablet held upright, `Large` for one pane up to a wide room.
- `SidebarStyle.headerDivider` leaves out the line under a `PantrixSidebar`'s header.

#### Testing

`com.pantrixui.android:testing`

- `TestShareSheet` keeps the files a screen sent, each share with its text and title, in `sharedFiles` (`SharedFiles`),
  and `TestShareSheet(takesFiles = false)` is a sheet that takes none. `performShortcut` types a shortcut that is a
  character with the keys Android's own keyboard has it on.

### Changed

#### Components

`com.pantrixui.android:components`

- `PantrixElasticDatePicker`'s `timeWindowButtons` go under the field where beside it they would leave the range no room
  for its words, as in a phone.
- `PantrixTwoPane` tells what each pane holds the pane's room as its window: `PantrixTheme.window` and
  `PantrixTheme.layout` answered for the whole window in a narrow pane too, as they never did in the scaffolds of panes.
- A `PantrixListDetailScaffold` on a foldable that lies flat, with its fold upright in the room, shows the list and the
  detail side by side from their least widths on, `minListWidth` and `minDetailWidth`: beside a rail such a screen left
  it one pane.
- A `PantrixCheckbox`, a `PantrixRadioButton` and a `PantrixSwitchButton` that are only read, with no `onClick` or
  `onCheckedChange`, reserve no touch target: one in a card that is pressed itself stands where the card puts it. One
  that is disabled keeps its target.

#### Tools

`com.pantrixui.android:detekt-rules`

- `UntaggedControl` reports a `PantrixCard` and a `PantrixTag` that are given an `onClick` and no `tagKey`.
- `UntaggedControl` reports a `PantrixListItem` that is given an `onCheckedChange` and no `tagKey`.

#### Coding assistants

`com.pantrixui.android:mcp`

- `PantrixMcp.server()` gives the `Server` of the protocol's Kotlin SDK 0.17.0, in place of 0.16.0, and the jar that
  runs by itself is 23 MB, in place of 19: it bundles what the SDK now brings, with its licences.

### Fixed

#### Foundation

`com.pantrixui.android:foundation`

- The phrases of `PantrixStrings.timeWords` count in the `digits` of their pack: an Arabic pack given the digits 0 to 9
  wrote "15 days ago" with Arabic's own.
- The i of an "fi" keeps its dot in a theme whose `locale` is Turkish, Azerbaijani, Crimean Tatar, Gagauz, Kazakh or
  Tatar, on a device set to another language too: Plus Jakarta Sans, as many typefaces, draws the two as one letter with
  a dotless i, which in those languages is another letter, and "grafik" was read "grafık". The roles of
  `PantrixTheme.typography` ask for the letters apart with `fontFeatureSettings`, beside what a style asks for itself.

#### Components

`com.pantrixui.android:components`

- `PantrixDateTextField`, `PantrixDateFilledTextField`, `PantrixTimeTextField` and `PantrixTimeFilledTextField` bound to
  a form's field hold the form while what is typed makes no day or time they take: a form was submitted without the
  date where one that may be left out was half typed or out of the field's bounds. `FormState.reset` empties such digits
  as well.
- A `PantrixTextArea` and a `PantrixFilledTextArea` that are not `enabled` hold no form with a text over their
  `maxLength`: nobody could shorten it. Its error, and that of a date or a time field, goes as it is disabled.
- A `scrollable` row of `PantrixTabs` that gets narrower, on a device that is folded or turned, keeps its selected tab
  in sight: it was left past the row's edge.
- A `PantrixDataTable` column with `fitsContent` has room for its header whether the rows are in its order or not, and
  for its place in an order of several columns: a header whose `sortedHeaderTextStyle` is the narrower was cut short.
- A calendar narrower than seven days says how tall it is when it is asked before it is laid out, as
  `Modifier.height(IntrinsicSize.Min)` asks: it said less than it took, and ran on over what stood under it.
- TalkBack presses each series of a place in a `PantrixChart` and in the round charts, the others by their names as
  actions of the place, and with `ChartTooltip(shared = false)` the place it points at is that series': only the first
  could be pressed.
- The frame round the `selectedCell` of a `PantrixDataTable` shown as a list goes no further than the room between two
  of a record's lines: it crossed the words above it.
- The legend of a `PantrixMeterGroup` stands where its `ChartLegendAlignment` says along the bar, in the middle unless
  told: it always stood at the start.
- What a component tells TalkBack in several parts is parted by its language's own mark, `listSeparator`, in the time
  fields, `PantrixElasticDatePicker`, a navigation destination with a badge, `PantrixDataTable`, `PantrixDiffView`, the
  trees, `PantrixJsonView` and `PantrixGraph`: Arabic was given a Latin comma.
- The body of a `PantrixDialog`, a `PantrixSheet` and a `PantrixPopover` shows the whole focus ring of its first control
  and its last: the scroll cut the side of the ring at its edge.
- What a `PantrixDialog`, a `PantrixSheet` or another modal holds is drawn by the `LocalDensity` it was opened in: a
  font scale of the app's own was forgotten there.
- The search field's example in `PantrixTextField`'s KDoc compiles.
- `SupportingPaneScaffoldStyle.besideFrom` keeps the supporting pane over the main content up to the class it names, as
  it says: a style given `Large` stood it beside in an Expanded room too. A fold that divides the room stands it beside
  all the same.

#### Tools

`com.pantrixui.android:detekt-rules`

- `UntaggedControl` takes a control whose `modifier` sets its tag with `Modifier.pantrixTestTag`, as it takes one tagged
  with Compose's `testTag`: it reported the library's own.

## [1.0.0] - 2026-12-24

The first release. It follows the API of Pantrix UI's Compose Multiplatform library 1.0.0.

### Added

#### Annotations

`com.pantrixui.android:annotations`

- `@PantrixComponent`, `@PantrixExample` and `@PantrixComponentPart`, which mark a component, its examples and its
  parts, as Pantrix UI's Compose Multiplatform library marks its own.

#### Foundation

`com.pantrixui.android:foundation`

- `PantrixTheme`, on a `DesignPreset` or in Pantrix's own look, light or dark as the system is, with its colours, type
  scale, icon sizes, shapes, spacing, elevation, shadows, motion, density and component styles: the tokens of Pantrix
  UI's design system, with the values of the Compose Multiplatform library. `PantrixTheme.isDark` says whether the
  nearest theme is dark, and `PantrixPreviewTheme` is the theme a preview shows a screen in.
- The icon size scale, `PantrixTheme.iconSizes`, from `xs` 12dp to `xl` 24dp, and the shadow scale,
  `PantrixTheme.shadows`, of shadows drawn as a page draws them (`Modifier.pantrixShadow`). A component's style asks for
  a step of either with an `IconSizeRole` or a `ShadowRole`, or for one off it with `IconSizeSpec.Fixed` or
  `ShadowSpec.Fixed`, and follows a theme given another scale. `PantrixOpacity` holds the shares of a colour the
  components lay over and under themselves, for a control of an app's own, and `ComponentTokenOverrides` sets a brand's
  shapes, sizes, switches (`flags`) and times (`millis`) in every style at once. `LocalPantrixGround` and
  `ProvidePantrixGround` tell the contrast check what a translucent fill of an app's own lies on.
- Plus Jakarta Sans, the theme's typeface, from the library's resources (`PantrixTypeface.Default`). On Android 7.0 and
  7.1 one file stands for every weight, and Android draws the bold itself.
- `PantrixStrings` in English, Turkish and Arabic, with lists joined as each language joins them (`PantrixStrings.list`,
  `ListConjunction`), and an app's own pack made from one of them by the words that change alone,
  `PantrixStrings.English.copy { close = "Schließen" }`; `PantrixLocale` with its order of texts, its digits, how it
  writes numbers and how a search compares its letters (`fold`, `contains`); and the days and times of `PantrixDate`,
  `PantrixTime`, `PantrixTimePoint` and `PantrixClock`.
- The adaptive window: `PantrixTheme.window`, with its width and height classes and its posture from the folds Jetpack
  WindowManager tells, `BoxWithPantrixWindow`, `PantrixLayout`, the panes and `Modifier.keepClearOfFolds`.
- Accessibility: Android's 48dp touch target, a focus ring a keyboard sees and that thickens with high contrast text,
  the device's reduced motion, high contrast text and colour correction followed while the app runs,
  `PantrixModalLayer`, room for a ring in what scrolls (`Modifier.scrollPadding`), and the touch target of a control
  pressed past what it draws (`Modifier.checkTouchTarget`).
- The device's services: the clipboard (`PantrixClipboard`), haptics, the keyboard for numbers, paste with Ctrl+V
  (`Modifier.onPaste`), shortcuts written with Ctrl (`PantrixShortcut`), the file picker and saver through the system's
  windows, files dropped from another app, the system's sheet for sending a text to another app (`ShareSheet`,
  `rememberShareSheet`), the system bars' icons and the pointer icons.
- Automation tags (`Modifier.pantrixTestTag`, `TestTagPolicy`), shown to UI automation as resource ids, the diagnostics
  of a running screen (`PantrixDiagnostics`, with `Modifier.checkGraphCycles`), the components' events
  (`PantrixAnalytics`) and `PantrixIcons`, some of them drawn filled for the destination an app is at (`HomeFilled`),
  with the whole set in `PantrixIcons.all`.

#### Components

`com.pantrixui.android:components`

- The elements, each as Pantrix UI's Compose Multiplatform library draws it on Android: `PantrixText` with its roles,
  `PantrixAutoText`, `PantrixLink`, `PantrixIcon`, `PantrixImage`, `PantrixDivider`, `PantrixSpinner`,
  `PantrixProgressCircle`, `PantrixSkeleton` and `PantrixSkeletonText`, `PantrixSurface`, `PantrixAvatar`,
  `PantrixBadge` and `PantrixBadgedBox`; the buttons, `PantrixButton`, `PantrixIconButton`, `PantrixButtonGroup` and
  `PantrixSegmentButton`; the choices, `PantrixCheckbox`, `PantrixTriStateCheckbox`, `PantrixRadioButton`,
  `PantrixRadioGroup`, `PantrixSwitchButton`, `PantrixChip` and `PantrixChoiceChip`, a chip of a row in which one is
  chosen, controlled or bound to a form's field (`rememberFormState`, `Rules`); `PantrixFileDrop` and `PantrixFileItem`;
  `PantrixKeycaps`, a shortcut's keys; and the scroll bar of a column or a list (`Modifier.pantrixVerticalScroll`,
  `Modifier.pantrixScrollBar`). A link is always underlined, as Android has it, and `pantrixTextLinkStyles` gives its
  look to a link inside a text of an app's own.
- The text fields, each as Pantrix UI's Compose Multiplatform library draws it on Android, on a `TextFieldState`, on a
  value or bound to a form's field: `PantrixTextField` and `PantrixFilledTextField`; `PantrixSecureTextField` and
  `PantrixFilledSecureTextField`, with the button that shows the text; `PantrixAutoResizeTextField` and
  `PantrixFilledAutoResizeTextField`, which set a text too long for their box smaller; and `PantrixTextArea` and
  `PantrixFilledTextArea`, of several lines, whose limit may be passed and counted in words (`TextLimit`). A text area
  has no handle to drag it taller, as Android is used by touch. A label says that its field may stay empty or has to be
  filled (`optional`, `required`), and a field of one line holds words beside its text (`prefix`, `suffix`). How a text
  is shown is the `TextFieldState` overloads' `outputTransformation`; the overloads of a value draw it as it is.
- The containers, each as Pantrix UI's Compose Multiplatform library draws it on Android: `PantrixCard` and
  `PantrixCardSkeleton`, `PantrixAlert`, `PantrixAccordion`, `PantrixEmptyState` and `PantrixTabs`; a screen's frames,
  `PantrixScaffold`, its navigation along the bottom of a narrow window and down the start of a wide one,
  `PantrixTopBar` with `PantrixBackButton` and the bar that collapses as the content scrolls (`PantrixTopBarState`,
  `Modifier.topBarScroll`), `PantrixPageScaffold` and `PantrixLazyPageScaffold`, `PantrixShowcaseScaffold`,
  `PantrixToolbar` and `PantrixStatusBar`; and the panes of a wide window and a fold, `PantrixTwoPane`,
  `PantrixListDetailScaffold`, `PantrixSupportingPaneScaffold` and `PantrixTabletopLayout`, which go back with the
  system's back gesture through AndroidX's navigationevent 1.2.0. A scaffold's navigation stands in no vertical bar,
  which is iOS's.
- The slots and the sizes a design asks for past the presets: `leading` and `trailing` on chips, segments, tabs, tags,
  menu rows, select options and commands; a page's own `heading` and `overline`, and a top bar's own title; `TagSize`
  and `ListItemSize`, four steps each; an inline `PantrixButton`; badges that write a large count short (`compact`) or
  pulse while something is live (`pulse`); dashed edges and lines (`DividerDash`); and in the styles the words' type and
  weight, a shadow in place of an elevation, and `IconButtonStyle`, apart from `ButtonStyle`.
- The navigation: `PantrixNavigationBar`, along the bottom alone, `PantrixNavigationRail`, with a header, a footer and
  an alignment for its destinations, `PantrixSidebar`, with its rail and its cards, and `PantrixBreadcrumb`, whose links
  are always underlined, as Android has it. A bar and a rail write every label, the one the app is at alone or none
  (`NavigationLabels`), a tab and a destination take one badge (`ItemBadge`), and the arrow keys of a connected keyboard
  walk the destinations without choosing them.
- The overlays: `PantrixDialog`, `PantrixModal`, `PantrixSheet`, `PantrixPopover`, `PantrixTooltip`, `PantrixMenu` and
  `PantrixMenuItem`, `PantrixSnackbarHost`, `PantrixSelect` and `PantrixMultiSelect`, `PantrixCommandPalette` with its
  commands' shortcuts (`PantrixCommand`, `Modifier.commandShortcuts`), its groups' counts and notes (`CommandGroup`) and
  the commands an app finds itself (`searching`), and `PantrixDiagnosticsInspector`, which shows over a debug build what
  the theme's diagnostics have found. A select's options stand in groups, with a note under them, a mark before them and
  a list wider than its box. An overlay keeps off a fold, a popup asks to close once what it stands beside is scrolled
  out of view, and a popover can let a press outside it through to what it lands on (`passesPresses`).
- The dates and times: `PantrixDatePicker`, a month's calendar that chooses a day or a stretch of days and walks its
  years; `PantrixTimePicker`, its columns by twenty-four hours or by twelve; `PantrixDateTextField`,
  `PantrixDateFilledTextField`, `PantrixTimeTextField` and `PantrixTimeFilledTextField`, which take digits in the
  language's order (`DateFieldFormat`, `DateTextFieldState`, `TimeTextFieldState`) and open their picker in a popover, a
  sheet or a dialog (`DatePickerPresentation`); and `PantrixElasticDatePicker`, Elastic UI's picker of a range of time,
  its ends a moment, a distance from now or now, with its quick menu (`PantrixQuickRange`, `ElasticQuickPanel`), the
  ranges used lately (`PantrixRecentRanges`) and its refresh by itself (`PantrixAutoRefresh`).
- The data: `PantrixListItem`, `PantrixTag`, `PantrixPagination`, `PantrixPageSize` and `PantrixPageJump`;
  `PantrixCarousel`, which turns by itself, goes round and shows its two buttons where a style asks for them, as a swipe
  turns the slides; `PantrixTreeView` and `PantrixLazyTreeView` (`TreeNode`, `TreeSource`, `TreeViewState`);
  `PantrixCodeBlock` (`CodeLine`, `CodeMark`, `codeLines`), `PantrixCodeEditor` with its find bar and its row of keys
  (`CodeEditorState`, `CodeKey`), `PantrixJsonView` (`JsonViewState`) and `PantrixDiffView` (`DiffViewState`);
  `PantrixDataTable`, whose columns are made wider by the arrow keys and by a screen reader or fit their content, whose
  cells span others, and whose rows take a tone, a fill, an accent or a quieter ink (`DataTableColumn`,
  `DataTableState`); and `PantrixGraph` (`GraphState`), which one finger moves, or two, so that one scrolls the page
  (`GraphPanning`). A tab in code is as wide as four spaces and is copied as a tab. Code, a table and a diff are
  scrolled by a finger, and by the arrow keys of a connected keyboard; a connected mouse has a table's scroll bars, the
  handles of its columns and a carousel's buttons.
- The charts: `PantrixChart`, which combines the series of `PantrixLineChart`, `PantrixAreaChart`, `PantrixBarChart`,
  `PantrixRangeChart`, `PantrixWaterfallChart` and `PantrixCandlestickChart` on its axes, with marks, a tooltip, data
  labels and a time axis (`ChartAxis`, `ChartReferenceLine`, `ChartTooltip`, `ChartDataLabels`, `ChartTime`). Bars and
  areas are stacked, as they are or as shares (`ChartStacking`), and bars, ranges and waterfalls lie on their side
  (`ChartOrientation`). `PantrixPieChart`, `PantrixPolarChart`, `PantrixGauge`, `PantrixMeterGroup`,
  `PantrixStatusTracker` and `PantrixSparkline`; `PantrixScatterChart`, whose bubbles say what they measure
  (`BubbleSizes`), `PantrixRadarChart`, `PantrixHeatmap` and `PantrixTreemap`; and `PantrixFunnelChart`,
  `PantrixSankeyChart` and `PantrixGanttChart`. Where a chart has no room for all of its labels,
  `ChartDataLabelPriority` says which are written first. A finger, a mouse, the keys and a screen reader point at their
  values (`ChartState`), and the place the arrow keys go to is said to a screen reader; two fingers, a mouse's wheel
  with Ctrl, a row of buttons and a navigator look closer (`ChartZoom`); dense series are thinned out
  (`ChartDecimation`); and a chart is taken out of the app as a PNG, an SVG or a PDF (`ChartExport`). A tooltip can stay
  open at the place pressed (`ChartTooltip.pin`), an axis can write each place its own way (`ChartPlaceLabel`), a
  heatmap's scale can be cut into named bands (`ChartColorScale`, `ChartColorBand`), and a funnel can stand as steps
  with what each lost (`FunnelLoss`). A press on a chart leaves the focus where it is, as a touch does on Android.
- A component's `tagKey` is its last parameter, followed only by the content it draws.

#### Material 3

`com.pantrixui.android:material3`

- A bridge between Pantrix's theme and Material 3's, both ways: `PantrixThemeFromMaterial` gives Pantrix's components
  inside a Material theme its colours, type and shapes, and the system bars' icons its dark unless it is told
  `followSystemBars = false`, and `MaterialThemeFromPantrix` gives Material's components inside a Pantrix theme
  Pantrix's. `toPantrixColors`, `toColorScheme`, `toPantrixTypography`, `toMaterialTypography`, `toPantrixShapes` and
  `toMaterialShapes` convert one theme's values to the other's, and `PantrixContentFromMaterial` and
  `MaterialContentFromPantrix` carry one system's content colour and text style to the other's components on a mixed
  screen. It is built against Material 3 1.5.0, the one of Compose's bill of materials, and an app's newer Material 3 is
  the one it gets.

#### Testing

`com.pantrixui.android:testing`

- `PantrixTestTheme`, finding by tag (`onPantrixNode`, `hasPantrixTag`), doubles of the device's services
  (`TestClipboard`, `TestFilePicker`, `TestFileSaver`, `TestShareSheet`, `RecordingAnalytics`, `RecordingHaptics`,
  `TestClock`), assertions (`assertNoFindings`, `assertTouchTargetOf`, `performShortcut`, `performPaste`), and
  `advanceTimeBy` and `advanceTimeByFrame`, which tell the composition what the test changed before the clock moves, as
  Robolectric does not.
- What Android tells the window of an overlay on a device and Robolectric does not: `untilShown` lets a dialog or a
  sheet come in, `pressOutsideThePopup` and `pressBesideThePopup` tell a menu or a popover of a press beside it,
  `pressAsTheWindowDoes` presses a key by the window's own steps, and `leaveTouchModeAsAKeyDoes` makes the screen one a
  keyboard is used on.

#### Detekt rules

`com.pantrixui.android:detekt-rules`

- The rule set `PantrixUIRule`, with the rules an app keeps too: `UntaggedControl` reports a control, or a chart given
  an `onSelect`, with no `tagKey`; `ImageWithoutDescription` an image that neither says what it shows nor says that it
  is decoration; and `FixedSideLayout` a layout of fixed sides, which does not turn where the language is read from the
  right. The library's own rules are in it as well, off unless they are turned on: `NoMaterialImport` reports an import
  of Material, and `DrawnPastTheFile` what a chart draws that its SVG and PDF would not hold.

#### Coding assistants

`com.pantrixui.android:mcp`

- The documents for coding assistants, written from the library's KDoc, its components' annotations and the demo's
  compiled examples: `llms.txt`, `llms-full.txt`, a page for each component, the modules' API, the guides for apps and
  the library as JSON (`pantrix-ui-android.json`, with its schema), in English and in Turkish; the skill
  `pantrix-ui-android`; and the MCP server that answers an assistant from them, over stdio or over HTTP
  (`PantrixMcp.server()`, `PantrixMcp.http()`), also as a jar that runs by itself.
