package com.pantrixui.android.foundation.l10n

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.staticCompositionLocalOf
import com.pantrixui.android.foundation.date.PantrixDate
import kotlin.math.round

/**
 * What components say or announce themselves, in one language. [forLocale] picks the pack for a locale, and English
 * stands in for a language without one.
 *
 * Every field's default is its English. An app's own pack names the fields it has words for,
 * `PantrixStrings(loading = "Laden", close = "Schließen")`, and goes on compiling when a new component brings a new
 * field: that one is said in English until the pack has words for it, which is heard and can be mended, where a
 * build that broke could not ship.
 *
 * @property loading What a spinner, a skeleton and a loading button are announced as.
 * @property on A toggle's state when it is on, as a screen reader reads it out.
 * @property off A toggle's state when it is off, as a screen reader reads it out.
 * @property indeterminate A checkbox's state when some of what it stands for is chosen and some is not, as a screen
 *   reader reads it out.
 * @property invalidInput What a control in error is announced as where it has no message of its own: a checkbox, a
 *   radio button, a switch or a select.
 * @property required What a field that has to be filled in is said to be, "Required": what a text field or a text
 *   area that is `required` writes at the end of its label, and a screen reader hears after the label's words.
 * @property close What the button that closes something is called: a dialog's, a sheet's, an alert's and a snackbar's.
 * @property clear What the button that empties a text field is called, and the one that clears a diagnostics
 *   inspector's findings.
 * @property characterCountTemplate What a text field's counter is announced as, with `{count}` where the number of
 *   characters entered goes and `{max}` where the limit does. [characterCount] fills it in.
 * @property showPassword What the button in a secure text field is called while the text is hidden: pressing it shows
 *   what was typed.
 * @property hidePassword What the same button is called while the text is shown: pressing it hides the text again.
 * @property removeTemplate What the button that takes an item out is called, with `{label}` where the item's own name
 *   goes: a chip's remove button. [remove] fills it in.
 * @property noOptions What a list of choices says in place of its rows while it has none: a select with no options.
 * @property noMatches What a list that is being searched says while nothing in it matches what was typed.
 * @property search What a field that searches a list is called, and what it shows while it is empty, where its caller
 *   gives it no words of its own.
 * @property back What the button that goes back to the screen before is called: a top bar's back button.
 * @property expanded The state of what is open, as a screen reader reads it out where the reader does not tell it
 *   by itself: an accordion's section, a sidebar's.
 * @property collapsed The same of what is closed.
 * @property breadcrumb What a trail of the pages above the one on screen is called: a breadcrumb's row.
 * @property currentPage The state of the page on screen in such a trail, as a screen reader reads it out.
 * @property showFullPath What the button that shows the pages a long trail has folded away is called.
 * @property previousSlide What the button that turns a carousel back a slide is called.
 * @property nextSlide What the button that turns a carousel on a slide is called.
 * @property slidePositionTemplate Where a carousel is, as a screen reader reads it out, with `{position}` where the
 *   slide's number goes and `{count}` where the number of slides does. [slidePosition] fills it in.
 * @property pauseSlides What the button that stops a carousel from turning by itself is called.
 * @property playSlides What the same button is called while the carousel is stopped: it lets it turn again.
 * @property itemCountTemplate How many things a folded part holds, as a screen reader reads it out, with `{count}`
 *   where the number goes: a JSON view's closed object or array, which shows the number alone. [itemCount] fills it
 *   in.
 * @property jsonUnreadableTemplate What a JSON view says over a text that is not JSON, with `{line}` and `{column}`
 *   where the place it stopped reading at goes. [jsonUnreadable] fills it in.
 * @property copy What the button that puts something on the clipboard is called: a JSON view's.
 * @property copied What that button is called, and says, right after it has done so.
 * @property levelTemplate How deep a part of a tree is, as a screen reader reads it out, with `{level}` where the
 *   number goes: a line of a JSON view, which shows it by its indent alone. [level] fills it in.
 * @property pagination What the row that moves between the pages of a long list is called: a pagination's.
 * @property previousPage What the button that goes back a page in such a row is called.
 * @property nextPage What the button that goes on a page in such a row is called.
 * @property pageTemplate What a page's button in such a row is called, with `{page}` where its number goes: the
 *   button shows the number alone. [page] fills it in.
 * @property pageOfTemplate Where such a row is, as it is written between the two buttons of a row too narrow for the
 *   pages' numbers, with `{page}` where the page's number goes and `{count}` where the number of pages does.
 *   [pageOf] fills it in.
 * @property firstPage What the button that goes to the first page of such a row is called.
 * @property lastPage What the button that goes to its last page is called.
 * @property perPage What stands before the choice of how many things a page of a list shows, and names that choice.
 * @property goToPage What stands before the field a page's number is typed in to go to it, and names that field.
 * @property sortedAscending The state of a table's column the rows are in the order of, smallest first, as a
 *   screen reader reads it out: a data table's header shows it by an arrow alone.
 * @property sortedDescending The same of a column the rows are in the order of, largest first.
 * @property notSorted The same of a column that can be pressed for its order and is not the one the rows are in.
 * @property sortOrderTemplate Which place a column has among the columns a table is in the order of, as a screen
 *   reader reads it out, with `{position}` where the number goes: the header shows the number alone. [sortOrder]
 *   fills it in.
 * @property selectRow What the box that chooses a row of a table is called, where the row has no name of its own.
 * @property selectRowTemplate What that box is called where the row has a name, with `{label}` where the name
 *   goes. [selectRow] fills it in.
 * @property selectAllRows What the box in a table's header that chooses every row is called.
 * @property rowDetails What the button that opens what a row of a table has under it is called, where the row has
 *   no name of its own.
 * @property rowDetailsTemplate What that button is called where the row has a name, with `{label}` where the name
 *   goes. [rowDetails] fills it in.
 * @property noRows What a table says in place of its rows while it has none.
 * @property rowRangeTemplate Which rows of how many a page of a table shows, as a table's foot writes it, with
 *   `{first}` and `{last}` where the first and the last row's numbers go and `{count}` where the number of all the
 *   rows does. [rowRange] fills it in.
 * @property selectedCountTemplate How many rows of a table are chosen, as a bar over the table writes it, with
 *   `{count}` where the number goes. [selectedCount] fills it in.
 * @property columnWidthTemplate What the end of a table's header is called, which a keyboard and a screen reader
 *   make its column wider and narrower by, with `{label}` where the column's name goes. [columnWidth] fills it in.
 * @property chart What a chart is called where it is given no description of its own: a screen reader says it before
 *   the names of the chart's series.
 * @property flowFromTemplate What a flow into a node of a sankey is called, in the node's tooltip and to a screen
 *   reader, with `{label}` where the name of the node it comes from goes. [flowFrom] fills it in.
 * @property flowToTemplate What a flow out of a node of a sankey is called, with `{label}` where the name of the
 *   node it goes to goes. [flowTo] fills it in.
 * @property openingValue What the value a candle of a chart opened at is called, in the candle's tooltip and to a
 *   screen reader, before the value itself.
 * @property highestValue What the highest value a candle reached is called.
 * @property lowestValue What the lowest value a candle reached is called.
 * @property closingValue What the value a candle closed at is called.
 * @property zoomIn What the button that looks closer at a chart is called.
 * @property zoomOut What the button that looks at a chart from further off is called.
 * @property resetZoom What the button that shows all of a chart again is called.
 * @property scrollBack What the button that moves a chart that is looked at closer towards its start is called.
 * @property scrollForward What the button that moves it towards its end is called.
 * @property rangeInView What the strip under a chart is called on which the part of the chart that is in view is
 *   marked, and moved: a screen reader says it before that part.
 * @property exportChart What the button that takes a chart out of the app as a file is called.
 * @property noData What a chart says while it has no value to draw: written in its plot, and to a screen reader.
 * @property total What the sum of a chart's stack is called: the row a tooltip writes it in, after the stack's values.
 * @property moreTemplate What a list says in the place of the rows it has no room for, with `{count}` where their
 *   number goes: a chart's tooltip under the rows it shows. [more] fills it in.
 * @property rangeTemplate A stretch from one thing to another, with `{first}` and `{last}` where their names go:
 *   how the part of a chart that is in view is said, from its first place to its last. [range] fills it in.
 * @property monthNames The twelve months by their short names, January first: what [month] names a month by, and
 *   so every date these words write.
 * @property dayMonthTemplate A day of a year without the year, with `{day}` and `{month}` where the day's number
 *   and the month's name go: what a chart's axis of time writes at a day. [dayMonth] fills it in.
 * @property monthYearTemplate A month of a year, with `{month}` and `{year}`. [monthYear] fills it in.
 * @property dateTemplate A day, with `{day}`, `{month}` and `{year}`. [date] fills it in.
 * @property digits The ten digits numbers are written in, from nought to nine: what [number] writes a number with,
 *   and so every number these words hold. The Arabic pack has the digits Arabic is written with; give it the
 *   English pack's `digits` to write them as English does.
 * @property decimalSeparator What stands between the whole of a quantity and its fraction: English's point, Turkish's
 *   comma. [decimal], [compact] and [percent] write with it.
 * @property groupSeparator What stands between each three digits of a quantity's whole, counted from its end:
 *   English's comma, Turkish's point. Empty for a language that writes its digits in one run.
 * @property percentTemplate A share of a hundred, with `{number}` where the number goes: the sign after it in
 *   English, before it in Turkish. [percent] fills it in.
 * @property thousandsTemplate A quantity counted in thousands, written short, with `{number}` where the number of
 *   thousands goes: `{number}K`. [compact] fills it in, as it does the three after it.
 * @property millionsTemplate The same of a quantity counted in millions.
 * @property billionsTemplate The same of a quantity counted in thousands of millions.
 * @property trillionsTemplate The same of a quantity counted in millions of millions, and of every larger one.
 * @property shareOfFirstTemplate What a stage of a funnel is as a share of the first stage, in the stage's tooltip and
 *   to a screen reader, with `{label}` where the share, written, goes. [shareOfFirst] fills it in.
 * @property shareOfPreviousTemplate What it is as a share of the stage before it. [shareOfPrevious] fills it in.
 * @property others What the one slice a pie gathers its smallest slices into is called.
 * @property today What the moment a Gantt chart is read at is called, over its line and to a screen reader.
 * @property commands What a list of the app's commands is called, as a screen reader announces it when it opens: a
 *   command palette's.
 * @property searchCommands What the field that searches the app's commands shows while it is empty, where its caller
 *   gives it no words of its own.
 * @property chooseFiles What a drop zone says first: the press that opens the picker, which a phone's zone is pressed
 *   for far more often than anything is dropped on it.
 * @property orDropHere What it says under that: a drag from another app beside it.
 * @property dropToAdd What a drop zone says while something is dragged over it.
 * @property filesAddedTemplate How many files a drop zone took, as a screen reader is told it, with `{count}` where
 *   the number goes. [filesAdded] fills it in.
 * @property filesRejectedTemplate How many it did not take, of a kind or a size it does not take. [filesRejected]
 *   fills it in.
 * @property bytesTemplate A file's size under a thousand bytes, with `{number}` where the number goes: `{number} B`.
 *   [fileSize] fills it in, as it does the three after it.
 * @property kilobytesTemplate The same counted in thousands of bytes: `{number} KB`.
 * @property megabytesTemplate The same counted in millions of bytes.
 * @property gigabytesTemplate The same counted in thousands of millions of bytes, and of every larger size.
 * @property longMonthNames The twelve months by their full names, January first: what [longMonth] names a month by,
 *   and so a calendar's title and a day said in full.
 * @property weekdayNames The seven days of the week by their full names, Monday first, as ISO 8601 numbers them:
 *   what [weekday] names a day by, and so a day said in full.
 * @property shortWeekdayNames The same by the short names a calendar writes over its columns: `Mo`, and `Pt` in
 *   Turkish. [shortWeekday] gives them.
 * @property longDateTemplate A day said in full, with `{weekday}`, `{day}`, `{month}` and `{year}`: what a screen
 *   reader hears a calendar's day as. [longDate] fills it in.
 * @property longMonthYearTemplate A month of a year with the month's full name, with `{month}` and `{year}`: a
 *   calendar's title. [longMonthYear] fills it in.
 * @property previousMonth What the button that turns a calendar back a month is called.
 * @property nextMonth What the button that turns a calendar on a month is called.
 * @property chooseYear What pressing a calendar's title does, as a screen reader tells it: it shows the years to
 *   choose from in place of the days.
 * @property rangeStart The state of the first day of a stretch of days on a calendar, as a screen reader reads it out.
 * @property inRange The state of a day between its first day and its last.
 * @property rangeEnd The state of its last day.
 * @property hour What a time picker's column of hours is called, over it and to a screen reader.
 * @property minute What its column of minutes is called.
 * @property period What its column of the two halves of the day is called, where the clock has twelve hours: `AM/PM`,
 *   and `ÖÖ/ÖS` in Turkish.
 * @property am The half of the day before noon, as a clock of twelve hours writes it: `AM`.
 * @property pm The half after noon: `PM`.
 * @property twelveHourTemplate A time by a clock of twelve hours, with `{time}` where the hour and the minute go and
 *   `{period}` where the half of the day does: `{time} {period}`, `2:05 PM`. [time] fills it in.
 * @property timeWords The phrases that count time, a function for each: "Last 15 minutes", "~ 2 hours ago".
 *   [PantrixTimeWords.English], `.Turkish` and `.Arabic` come with the packs.
 * @property quickSelect What an elastic date picker's choice of a range by an amount and a unit is called, over it.
 * @property dateQuickSelect What the button that opens an elastic date picker's quick menu is called, to a screen
 *   reader.
 * @property commonlyUsed The title over the ranges a quick menu offers by name.
 * @property recentlyUsed The title over the ranges a reader chose lately.
 * @property lastTime The choice of a range that ends now, beside an amount: Last 15 minutes.
 * @property nextTime The choice of a range that starts now: Next 15 minutes.
 * @property apply What the button that takes a choice is called.
 * @property update What the button that takes an edit of a range that waits is called.
 * @property refresh What the button that reads a range again is called.
 * @property previousTimeWindow What the button that moves a range back by its own length is called.
 * @property nextTimeWindow What the button that moves it on by its length is called.
 * @property absoluteTime The tab of an end of a range that is a moment on the calendar.
 * @property relativeTime The tab of an end that is an amount of time from now.
 * @property nowTime The tab of an end that is now.
 * @property nowTimeExplained What the tab of an end that is now says of it.
 * @property setStartToNow What the button that makes a range's start now is called.
 * @property setEndToNow What the button that makes a range's end now is called.
 * @property startDate What the start of a range is called, on its button and to a screen reader.
 * @property endDate What its end is called.
 * @property needsUpdating What a screen reader is told of an end whose edit waits.
 * @property invalidDate What it is told of an end that falls before the start.
 * @property showDates What a press on that button does, as a screen reader tells it.
 * @property thisWeek A range by its name: the week of now.
 * @property thisMonth The month of now.
 * @property thisYear The year of now.
 * @property yesterday The day before today.
 * @property weekToDate From the start of the week to now.
 * @property monthToDate From the start of the month to now.
 * @property yearToDate From the start of the year to now.
 * @property timeTense The name a screen reader hears of the choice between the last and the next amount of time.
 * @property timeValue The name of the field of an amount of time.
 * @property timeUnit The name of the choice of a unit of time.
 * @property autoRefresh What a picker's refresh by itself is called: on the field that sets nothing else.
 * @property refreshEvery The switch that turns the refresh by itself on, before its amount and unit.
 * @property timeZone What the line naming the time zone a picker's moments are in starts with.
 * @property secondsShort A second written short after a number, where the room is a word's: "5 s".
 * @property minutesShort A minute written short: "5 m".
 * @property hoursShort An hour written short: "5 h".
 * @property dayLetters What a date field's pattern writes a day's two digits as: "DD" in "DD/MM/YYYY", the pattern its
 *   box shows while it is empty and its error names.
 * @property monthLetters What it writes a month's two digits as.
 * @property yearLetters What it writes a year's four digits as.
 * @property day The name of a day's part of a date, as a screen reader is told the order a date field takes them in.
 * @property month The name of a month's part.
 * @property year The name of a year's part.
 * @property openCalendar What a date field's button that opens its calendar is called.
 * @property dateFormatTemplate What a date field says of a date that is not written whole, with `{pattern}` where its
 *   pattern goes.
 * @property noSuchDay What it says of a date the calendar has no such day for: the 31st of February.
 * @property dayNotAllowed What it says of a day that is there but cannot be chosen.
 * @property dateBetweenTemplate What it says of a day before its first or after its last, with `{start}` and `{end}`
 *   where they go.
 * @property dateFromTemplate What it says of a day before its first, where it has no last.
 * @property dateUntilTemplate What it says of a day after its last, where it has no first.
 * @property hourLetters What a time field's pattern writes an hour's two digits as: "HH" in "HH:MM", the pattern its
 *   box shows while it is empty and its error names.
 * @property minuteLetters What it writes a minute's two digits as.
 * @property chooseTime What a time field's button that opens its picker is called.
 * @property timeFormatTemplate What a time field says of a time that is not written whole, with `{pattern}` where its
 *   pattern goes.
 * @property noSuchTime What it says of a time the clock has not: 25 o'clock, or a 60th minute.
 * @property timeBetweenTemplate What it says of a time before its first or after its last, with `{start}` and `{end}`
 *   where they go.
 * @property timeFromTemplate What it says of a time before its first, where it has no last.
 * @property timeUntilTemplate What it says of a time after its last, where it has no first.
 * @property listWidth What the handle between a list and its detail is called, which a keyboard and a screen reader
 *   make the list wider and narrower by.
 * @property supportingPaneWidth What the handle between a screen's main content and its supporting pane is called,
 *   which a keyboard and a screen reader make the supporting pane wider and narrower by.
 * @property diagnostics What the list of what a theme's diagnostics have found is called: a diagnostics inspector's.
 * @property findingCountTemplate How many findings the diagnostics have, as the button that opens their list is read
 *   out, with `{count}` where the number goes. [findingCount] fills it in.
 * @property notOnScreen What a finding whose node is gone, or that has none, says in place of being shown on the
 *   screen.
 * @property moreActions What the button that opens the actions a page's bar has no room for is called.
 * @property overLimitTemplate What a text area's counter says once its text is past its limit, with `{count}` where
 *   the number of characters past it goes. [overLimit] fills it in.
 * @property tooLong What a text area bound to a form's field says is wrong with a text past its limit: the field's
 *   error, under which the counter says how far past it the text is.
 * @property replace What a code editor's find bar calls putting a text in place of the match that is selected: its
 *   button, the field that holds that text, and the button that shows the field.
 * @property replaceAll What the button that puts a text in place of every match of a code editor's search is called.
 * @property matchCase What the switch of a code editor's search that tells capitals from small letters is called.
 * @property wholeWord What the switch of a code editor's search that matches only whole words is called.
 * @property regularExpression What the switch of a code editor's search that reads what is looked for as a regular
 *   expression is called.
 * @property previousMatch What the button that goes to the match before the selection is called.
 * @property nextMatch What the button that goes to the match after the selection is called.
 * @property matchPositionTemplate Which match of a code editor's search is selected, as its find bar writes it, with
 *   `{position}` and `{count}` where they go. [matchPosition] fills it in.
 * @property matchCountTemplate How many matches a code editor's search found while none is selected, with `{count}`
 *   where the number goes. [matchCount] fills it in.
 * @property invalidRegularExpression What a code editor's find bar says of a regular expression that cannot be read.
 * @property indent What the key of a code editor's row over a phone's keyboard that indents, as Tab does, is called.
 * @property undo What the key of that row that takes the last change back is called.
 * @property redo What the key of that row that makes a change taken back again is called.
 * @property caretLeft What the key of that row that moves the caret a character to the left is called.
 * @property caretRight What the key of that row that moves the caret a character to the right is called.
 * @property caretUp What the key of that row that moves the caret a line up is called.
 * @property caretDown What the key of that row that moves the caret a line down is called.
 * @property codeEditor What a screen reader calls a code editor whose call gives it no name of its own.
 * @property codeEditorKeysTemplate What a screen reader says of a code editor that a keyboard writes in, with `{label}`
 *   where its name goes: that Tab indents, and how the keyboard leaves it. [codeEditorKeys] fills it in.
 * @property paneSize What the handle between two panes is called, which a keyboard and a screen reader make the first
 *   pane larger and smaller by: wider beside the second, taller above it.
 * @property fitToView What the button is called that shows all of what a view holds at once, as large as it fits: a
 *   graph's, which looks at all its cards.
 * @property itemPositionTemplate Where an item stands among those beside it, as a screen reader reads it out, with
 *   `{position}` and `{count}` where they go: a graph's card among its siblings. [itemPosition] fills it in.
 * @property statusBar What a screen reader calls the bar at the bottom of a window or a pane that says how things
 *   stand, a document's lines and its position, where its caller gives it no name of its own.
 * @property diffRemovedTemplate What a screen reader is told of a line a comparison's second text took out, with
 *   `{line}` where its number in the first goes. [diffRemoved] fills it in.
 * @property diffAddedTemplate What a screen reader is told of a line a comparison's second text put in, with `{line}`
 *   where its number there goes. [diffAdded] fills it in.
 * @property diffUnchangedLinesTemplate What a comparison's row of folded unchanged lines says, with `{count}` where how
 *   many it holds goes. [diffUnchangedLines] fills it in.
 * @property diffSummaryTemplate What a screen reader is told of how many lines a comparison's changes put in and took
 *   out, with `{added}` and `{removed}` where they go. [diffSummary] fills it in.
 * @property diffNoChanges What a comparison of two texts that are the same says over them.
 * @property diffChange What a screen reader calls a change of a comparison, before its place among the changes as it
 *   is gone to.
 * @property fullDateTemplate A day written with its month's full name and no day of the week, with `{day}`, `{month}`
 *   and `{year}`: a date a title or a card shows. [fullDate] fills it in.
 * @property listPairTemplate Two names in a sentence, with `{first}` and `{second}`: `createdAt and eta`. [list]
 *   fills it in.
 * @property listSeparator What stands between the names of a longer list but the last two: the comma and its space.
 * @property listEndTemplate The last name of a list of three or more after those before it, with `{rest}` and
 *   `{last}`: `a, b, and c`. [list] fills it in.
 * @property listOrPairTemplate Two names of which one is meant, with `{first}` and `{second}`: `a string or null`.
 *   [list] fills it in with [ListConjunction.Or].
 * @property listOrEndTemplate The last name of a list of three or more of which one is meant, after those before it,
 *   with `{rest}` and `{last}`: `a, b, or c`. [list] fills it in with [ListConjunction.Or].
 * @property othersTemplate The names a list does not say, counted, as the last of the list, with `{count}`: `3 more`
 *   in `a, b, and 3 more`. [listWithMore] fills it in.
 * @property unsaved What a screen reader hears of a tab whose document has changes that are not saved, after its
 *   label.
 * @property searching What a list that is being searched says while the search the app asked for has not answered
 *   yet, and nothing in it matches: a command palette's.
 * @property optional What a field that may stay empty writes at the end of its label, and a screen reader hears after
 *   the label's words.
 * @property cancel What the button that leaves something without doing it is called: a command palette's over the
 *   whole of a phone's screen, beside its field.
 */
@Immutable
@Suppress("TooManyFunctions") // One function for each sentence a value is written into, and the sentences are many.
public data class PantrixStrings(
    public val loading: String = "Loading",
    public val on: String = "On",
    public val off: String = "Off",
    public val indeterminate: String = "Partially selected",
    public val invalidInput: String = "Invalid input",
    public val required: String = "Required",
    public val close: String = "Close",
    public val clear: String = "Clear",
    public val characterCountTemplate: String = "Characters entered: {count} of {max}",
    public val showPassword: String = "Show password",
    public val hidePassword: String = "Hide password",
    public val removeTemplate: String = "Remove {label}",
    public val noOptions: String = "No options",
    public val noMatches: String = "No matches",
    public val search: String = "Search",
    public val back: String = "Back",
    public val expanded: String = "Expanded",
    public val collapsed: String = "Collapsed",
    public val breadcrumb: String = "Breadcrumb",
    public val currentPage: String = "Current page",
    public val showFullPath: String = "Show full path",
    public val previousSlide: String = "Previous slide",
    public val nextSlide: String = "Next slide",
    public val slidePositionTemplate: String = "Slide {position} of {count}",
    public val pauseSlides: String = "Pause slides",
    public val playSlides: String = "Play slides",
    public val itemCountTemplate: String = "Items: {count}",
    public val jsonUnreadableTemplate: String = "JSON could not be read: line {line}, column {column}",
    public val copy: String = "Copy",
    public val copied: String = "Copied",
    public val levelTemplate: String = "Level {level}",
    public val pagination: String = "Pagination",
    public val previousPage: String = "Previous page",
    public val nextPage: String = "Next page",
    public val pageTemplate: String = "Page {page}",
    public val pageOfTemplate: String = "Page {page} of {count}",
    public val firstPage: String = "First page",
    public val lastPage: String = "Last page",
    public val perPage: String = "Per page",
    public val goToPage: String = "Go to page",
    public val sortedAscending: String = "Sorted ascending",
    public val sortedDescending: String = "Sorted descending",
    public val notSorted: String = "Not sorted",
    public val sortOrderTemplate: String = "Sort order {position}",
    public val selectRow: String = "Select row",
    public val selectRowTemplate: String = "Select {label}",
    public val selectAllRows: String = "Select all rows",
    public val rowDetails: String = "Details",
    public val rowDetailsTemplate: String = "Details of {label}",
    public val noRows: String = "No rows",
    public val rowRangeTemplate: String = "{first}–{last} of {count}",
    public val selectedCountTemplate: String = "{count} selected",
    public val columnWidthTemplate: String = "Width of {label}",
    public val chart: String = "Chart",
    public val flowFromTemplate: String = "From {label}",
    public val flowToTemplate: String = "To {label}",
    public val openingValue: String = "Open",
    public val highestValue: String = "High",
    public val lowestValue: String = "Low",
    public val closingValue: String = "Close",
    public val zoomIn: String = "Zoom in",
    public val zoomOut: String = "Zoom out",
    public val resetZoom: String = "Reset zoom",
    public val scrollBack: String = "Scroll back",
    public val scrollForward: String = "Scroll forward",
    public val rangeInView: String = "Range in view",
    public val rangeTemplate: String = "{first} to {last}",
    public val exportChart: String = "Export",
    public val noData: String = "No data",
    public val total: String = "Total",
    public val moreTemplate: String = "+{count} more",
    public val monthNames: List<String> = ENGLISH_MONTHS,
    public val dayMonthTemplate: String = "{month} {day}",
    public val monthYearTemplate: String = "{month} {year}",
    public val dateTemplate: String = "{month} {day}, {year}",
    public val digits: String = "0123456789",
    public val decimalSeparator: String = ".",
    public val groupSeparator: String = ",",
    public val percentTemplate: String = "{number}%",
    public val thousandsTemplate: String = "{number}K",
    public val millionsTemplate: String = "{number}M",
    public val billionsTemplate: String = "{number}B",
    public val trillionsTemplate: String = "{number}T",
    public val shareOfFirstTemplate: String = "{label} of the first",
    public val shareOfPreviousTemplate: String = "{label} of the previous",
    public val others: String = "Other",
    public val today: String = "Today",
    public val commands: String = "Commands",
    public val searchCommands: String = "Search commands",
    public val chooseFiles: String = "Choose files",
    public val orDropHere: String = "or drop them here",
    public val dropToAdd: String = "Drop to add",
    public val filesAddedTemplate: String = "Files added: {count}",
    public val filesRejectedTemplate: String = "Files not accepted: {count}",
    public val bytesTemplate: String = "{number} B",
    public val kilobytesTemplate: String = "{number} KB",
    public val megabytesTemplate: String = "{number} MB",
    public val gigabytesTemplate: String = "{number} GB",
    public val longMonthNames: List<String> = ENGLISH_LONG_MONTHS,
    public val weekdayNames: List<String> = ENGLISH_WEEKDAYS,
    public val shortWeekdayNames: List<String> = ENGLISH_SHORT_WEEKDAYS,
    public val longDateTemplate: String = "{weekday}, {month} {day}, {year}",
    public val longMonthYearTemplate: String = "{month} {year}",
    public val previousMonth: String = "Previous month",
    public val nextMonth: String = "Next month",
    public val chooseYear: String = "Choose year",
    public val rangeStart: String = "Range start",
    public val inRange: String = "In range",
    public val rangeEnd: String = "Range end",
    public val hour: String = "Hour",
    public val minute: String = "Minute",
    public val period: String = "AM/PM",
    public val am: String = "AM",
    public val pm: String = "PM",
    public val twelveHourTemplate: String = "{time} {period}",
    public val timeWords: PantrixTimeWords = PantrixTimeWords.English,
    public val quickSelect: String = "Quick select",
    public val dateQuickSelect: String = "Date quick select",
    public val commonlyUsed: String = "Commonly used",
    public val recentlyUsed: String = "Recently used",
    public val lastTime: String = "Last",
    public val nextTime: String = "Next",
    public val apply: String = "Apply",
    public val update: String = "Update",
    public val refresh: String = "Refresh",
    public val previousTimeWindow: String = "Previous time window",
    public val nextTimeWindow: String = "Next time window",
    public val absoluteTime: String = "Absolute",
    public val relativeTime: String = "Relative",
    public val nowTime: String = "Now",
    public val nowTimeExplained: String =
        "Setting the time to now means that on every refresh this time is set to the time of the refresh.",
    public val setStartToNow: String = "Set start date and time to now",
    public val setEndToNow: String = "Set end date and time to now",
    public val startDate: String = "Start date",
    public val endDate: String = "End date",
    public val needsUpdating: String = "Needs updating",
    public val invalidDate: String = "Invalid date",
    public val showDates: String = "Show dates",
    public val thisWeek: String = "This week",
    public val thisMonth: String = "This month",
    public val thisYear: String = "This year",
    public val yesterday: String = "Yesterday",
    public val weekToDate: String = "Week to date",
    public val monthToDate: String = "Month to date",
    public val yearToDate: String = "Year to date",
    public val timeTense: String = "Time tense",
    public val timeValue: String = "Time value",
    public val timeUnit: String = "Time unit",
    public val autoRefresh: String = "Auto refresh",
    public val refreshEvery: String = "Refresh every",
    public val timeZone: String = "Time zone",
    public val secondsShort: String = "s",
    public val minutesShort: String = "m",
    public val hoursShort: String = "h",
    public val dayLetters: String = "DD",
    public val monthLetters: String = "MM",
    public val yearLetters: String = "YYYY",
    public val day: String = "Day",
    public val month: String = "Month",
    public val year: String = "Year",
    public val openCalendar: String = "Open calendar",
    public val dateFormatTemplate: String = "Enter the date as {pattern}",
    public val noSuchDay: String = "There is no such day",
    public val dayNotAllowed: String = "This day cannot be chosen",
    public val dateBetweenTemplate: String = "Choose a day from {start} to {end}",
    public val dateFromTemplate: String = "Choose {start} or a later day",
    public val dateUntilTemplate: String = "Choose {end} or an earlier day",
    public val hourLetters: String = "HH",
    public val minuteLetters: String = "MM",
    public val chooseTime: String = "Choose time",
    public val timeFormatTemplate: String = "Enter the time as {pattern}",
    public val noSuchTime: String = "There is no such time",
    public val timeBetweenTemplate: String = "Choose a time from {start} to {end}",
    public val timeFromTemplate: String = "Choose {start} or a later time",
    public val timeUntilTemplate: String = "Choose {end} or an earlier time",
    public val listWidth: String = "List width",
    public val supportingPaneWidth: String = "Supporting pane width",
    public val diagnostics: String = "Diagnostics",
    public val findingCountTemplate: String = "Findings: {count}",
    public val notOnScreen: String = "Not on screen",
    public val moreActions: String = "More actions",
    public val overLimitTemplate: String = "{count} over the limit",
    public val tooLong: String = "Too long",
    public val replace: String = "Replace",
    public val replaceAll: String = "Replace all",
    public val matchCase: String = "Match case",
    public val wholeWord: String = "Whole word",
    public val regularExpression: String = "Regular expression",
    public val previousMatch: String = "Previous match",
    public val nextMatch: String = "Next match",
    public val matchPositionTemplate: String = "{position} of {count}",
    public val matchCountTemplate: String = "Matches: {count}",
    public val invalidRegularExpression: String = "Invalid regular expression",
    public val indent: String = "Indent",
    public val undo: String = "Undo",
    public val redo: String = "Redo",
    public val caretLeft: String = "Move left",
    public val caretRight: String = "Move right",
    public val caretUp: String = "Move up",
    public val caretDown: String = "Move down",
    public val codeEditor: String = "Code editor",
    public val codeEditorKeysTemplate: String = "{label}. Tab indents. Press Escape, then Tab, to leave.",
    public val paneSize: String = "Pane size",
    public val fitToView: String = "Fit to view",
    public val itemPositionTemplate: String = "{position} of {count}",
    public val statusBar: String = "Status",
    public val diffRemovedTemplate: String = "Removed, line {line}",
    public val diffAddedTemplate: String = "Added, line {line}",
    public val diffUnchangedLinesTemplate: String = "Unchanged lines: {count}",
    public val diffSummaryTemplate: String = "Added: {added}, removed: {removed}",
    public val diffNoChanges: String = "No changes",
    public val diffChange: String = "Change",
    public val fullDateTemplate: String = "{month} {day}, {year}",
    public val listPairTemplate: String = "{first} and {second}",
    public val listSeparator: String = ", ",
    public val listEndTemplate: String = "{rest}, and {last}",
    public val listOrPairTemplate: String = "{first} or {second}",
    public val listOrEndTemplate: String = "{rest}, or {last}",
    public val othersTemplate: String = "{count} more",
    public val unsaved: String = "Unsaved",
    public val searching: String = "Searching",
    public val optional: String = "Optional",
    public val cancel: String = "Cancel"
) {
    init {
        require(digits.length == DIGITS) { "Numbers are written with ten digits, nought to nine: \"$digits\"" }
        require(decimalSeparator.isNotEmpty() && decimalSeparator != groupSeparator) {
            "A fraction is told from the whole by a mark of its own, and from a group of three: " +
                "\"$decimalSeparator\", and \"$groupSeparator\" between groups"
        }
        listOf(percentTemplate, thousandsTemplate, millionsTemplate, billionsTemplate, trillionsTemplate).forEach {
            require(NUMBER_PLACEHOLDER in it) { "A number's template says where the number goes, {number}: \"$it\"" }
        }
        require(monthNames.size == MONTHS) { "A year has twelve months, January first: $monthNames" }
        require(longMonthNames.size == MONTHS) { "A year has twelve months, January first: $longMonthNames" }
        listOf(weekdayNames, shortWeekdayNames).forEach {
            require(it.size == DAYS_IN_A_WEEK) { "A week has seven days, Monday first: $it" }
        }
        require(TIME_PLACEHOLDER in twelveHourTemplate && PERIOD_PLACEHOLDER in twelveHourTemplate) {
            "A time of twelve hours says where the time and the half of the day go, {time} and {period}: " +
                "\"$twelveHourTemplate\""
        }
        require(PATTERN_PLACEHOLDER in dateFormatTemplate) {
            "A date's pattern is said where it goes, {pattern}: \"$dateFormatTemplate\""
        }
        require(START_PLACEHOLDER in dateBetweenTemplate && END_PLACEHOLDER in dateBetweenTemplate) {
            "A stretch of days says where its first and last go, {start} and {end}: \"$dateBetweenTemplate\""
        }
        require(START_PLACEHOLDER in dateFromTemplate) { "A first day goes where {start} is: \"$dateFromTemplate\"" }
        require(END_PLACEHOLDER in dateUntilTemplate) { "A last day goes where {end} is: \"$dateUntilTemplate\"" }
        require(PATTERN_PLACEHOLDER in timeFormatTemplate) {
            "A time's pattern is said where it goes, {pattern}: \"$timeFormatTemplate\""
        }
        require(START_PLACEHOLDER in timeBetweenTemplate && END_PLACEHOLDER in timeBetweenTemplate) {
            "A stretch of times says where its first and last go, {start} and {end}: \"$timeBetweenTemplate\""
        }
        require(START_PLACEHOLDER in timeFromTemplate) { "A first time goes where {start} is: \"$timeFromTemplate\"" }
        require(END_PLACEHOLDER in timeUntilTemplate) { "A last time goes where {end} is: \"$timeUntilTemplate\"" }
    }

    /**
     * [value] in this language's digits: `12` as `12`, and as `١٢` where the digits are Arabic's. A sign before the
     * number is kept as it is. What a component writes a number with where it shows one: a page's number, a count.
     */
    public fun number(value: Int): String {
        val written = value.toString()
        if (digits == WESTERN_DIGITS) return written
        return written.map { sign -> sign.digitToIntOrNull()?.let(digits::get) ?: sign }.joinToString("")
    }

    /**
     * [value] as a quantity is written in this language: `1234.5` as `1,234.5`, as `1.234,5` in Turkish and as
     * `١٬٢٣٤٫٥` in Arabic. What a chart writes beside its axis, and what any screen writes an amount or a
     * measure with. A number that only counts or names, a page's or a year's, is [number]'s, which puts no mark
     * between its digits.
     *
     * It is rounded to [fractionDigits] after the mark, a half away from nought, and the noughts that end a fraction
     * are left out down to [minFractionDigits]: `2.50` is `2.5`, and `2.50` with two of both. A Double holds fifteen
     * digits to be trusted, and what is asked for past them is not written.
     *
     * The same on every Android version: it is worked out here, and asks the system for no format of its own.
     *
     * @param grouped whether each three digits of the whole are set apart by [groupSeparator].
     */
    public fun decimal(
        value: Number,
        fractionDigits: Int = 2,
        minFractionDigits: Int = 0,
        grouped: Boolean = true
    ): String = writeDecimal(value.toDouble(), minFractionDigits..fractionDigits, grouped)

    /**
     * [value] written short, by the thousand: `1234` as `1.2K`, `2500000` as `2.5M`, and in Turkish as `1,2 B` and
     * `2,5 Mn`. What stands where there is no room for every digit: beside a chart's axis, in a badge, on a card.
     * Below a thousand it is [decimal]'s.
     *
     * It is rounded to [fractionDigits] after the mark, and the noughts that end a fraction are left out down to
     * [minFractionDigits]: `319000` is `319K`, and `319.0K` with one of both, as a column of figures that all show a
     * digit after the mark writes it. A number that rounds up to a thousand of its kind is one of the next, `999950`
     * being `1M` and not `1000K`.
     */
    public fun compact(
        value: Number,
        fractionDigits: Int = 1,
        minFractionDigits: Int = 0
    ): String = writeCompact(value.toDouble(), minFractionDigits..fractionDigits)

    /**
     * [share] of a whole as a share of a hundred: `0.256` as `26%`, as `%26` in Turkish, and `1.0` as `100%`.
     * [fractionDigits] are those of the number before the sign: `0.256` with one is `25.6%`. The noughts that end its
     * fraction are left out down to [minFractionDigits]: `0.05` with one is `5%`, and `5.0%` with one of both.
     */
    public fun percent(
        share: Number,
        fractionDigits: Int = 0,
        minFractionDigits: Int = 0
    ): String = writePercent(share.toDouble(), minFractionDigits..fractionDigits)

    /**
     * `Characters entered: {count} of {max}` as `Characters entered: 12 of 40`: what a screen reader says for a text
     * field's counter, which shows digits alone.
     *
     * It is worded so that no language needs the number to agree with the noun, which a template cannot do.
     *
     * @param count how many characters the field holds.
     * @param max how many characters it may hold.
     */
    public fun characterCount(
        count: Int,
        max: Int
    ): String = characterCountTemplate
        .replace(COUNT_PLACEHOLDER, number(count))
        .replace(MAX_PLACEHOLDER, number(max))

    /**
     * `Remove {label}` as `Remove Kotlin`: what a screen reader says for the button that takes [label] out, so that a
     * row of such buttons can be told apart.
     *
     * The name goes in as it is written, with no ending added to it, which a template could not get right in a
     * language that inflects.
     */
    public fun remove(label: String): String = removeTemplate.replace(LABEL_PLACEHOLDER, label)

    /**
     * `Slide {position} of {count}` as `Slide 2 of 5`: what a screen reader says for where a carousel is, which
     * shows dots alone. [position] counts from one.
     *
     * It is worded so that no language needs the number to agree with the noun, which a template cannot do.
     *
     * @param count how many slides the carousel has.
     */
    public fun slidePosition(
        position: Int,
        count: Int
    ): String = slidePositionTemplate
        .replace(POSITION_PLACEHOLDER, number(position))
        .replace(COUNT_PLACEHOLDER, number(count))

    /**
     * `Items: {count}` as `Items: 3`: what a screen reader says for how many things a folded object or array of a
     * JSON view holds, which shows the number alone.
     *
     * It is worded so that no language needs the number to agree with the noun, which a template cannot do.
     *
     * @param count how many items the folded object or array holds.
     */
    public fun itemCount(count: Int): String = itemCountTemplate.replace(COUNT_PLACEHOLDER, number(count))

    /**
     * `Findings: {count}` as `Findings: 3`: what a screen reader says for the button of a diagnostics inspector, which
     * shows the number alone. Worded, as [itemCount] is, so that no language needs the number to agree with a noun.
     *
     * @param count how many findings the inspector holds.
     */
    public fun findingCount(count: Int): String = findingCountTemplate.replace(COUNT_PLACEHOLDER, number(count))

    /**
     * `{count} over the limit` as `12 over the limit`: what a text area's counter says, and a screen reader is told,
     * once its text is past its limit. Worded, as [itemCount] is, so that no language needs the number to agree with a
     * noun.
     *
     * @param count how many characters the text is past its limit.
     */
    public fun overLimit(count: Int): String = overLimitTemplate.replace(COUNT_PLACEHOLDER, number(count))

    /**
     * `{position} of {count}` as `3 of 41`: which match of a code editor's search is selected, as its find bar writes
     * it and a screen reader reads it out.
     *
     * @param position the place of the selected match among them, counted from one.
     * @param count how many matches the search found.
     */
    public fun matchPosition(
        position: Int,
        count: Int
    ): String = matchPositionTemplate
        .replace(POSITION_PLACEHOLDER, number(position))
        .replace(COUNT_PLACEHOLDER, number(count))

    /**
     * `{position} of {count}` as `2 of 4`: where an item stands among those beside it, as a screen reader reads it
     * out, a graph's card among its siblings.
     *
     * @param position the item's place among them, counted from one.
     * @param count how many items stand there together.
     */
    public fun itemPosition(
        position: Int,
        count: Int
    ): String = itemPositionTemplate
        .replace(POSITION_PLACEHOLDER, number(position))
        .replace(COUNT_PLACEHOLDER, number(count))

    /**
     * `Matches: {count}` as `Matches: 41`: how many matches a code editor's search found, while none of them is
     * selected. Worded, as [itemCount] is, so that no language needs the number to agree with a noun.
     *
     * @param count how many matches the search found.
     */
    public fun matchCount(count: Int): String = matchCountTemplate.replace(COUNT_PLACEHOLDER, number(count))

    /**
     * `{label}. Tab indents. Press Escape, then Tab, to leave.` as `Settings. Tab indents. …`: what a screen reader
     * says of a code editor that a keyboard writes in, where Tab indents and does not move the focus on.
     *
     * @param label the editor's name.
     */
    public fun codeEditorKeys(label: String): String = codeEditorKeysTemplate.replace(LABEL_PLACEHOLDER, label)

    /**
     * `JSON could not be read: line {line}, column {column}` as `JSON could not be read: line 3, column 14`: what a
     * JSON view says over a text it could not read, with the place it stopped at. Both count from one.
     *
     * @param line the line the reading stopped at.
     * @param column the column the reading stopped at.
     */
    public fun jsonUnreadable(
        line: Int,
        column: Int
    ): String = jsonUnreadableTemplate
        .replace(LINE_PLACEHOLDER, number(line))
        .replace(COLUMN_PLACEHOLDER, number(column))

    /**
     * `Level {level}` as `Level 2`: what a screen reader says for how deep a part of a tree is, which the eye is told
     * by an indent. [level] counts from one: the outermost part is at the first level.
     */
    public fun level(level: Int): String = levelTemplate.replace(LEVEL_PLACEHOLDER, number(level))

    /**
     * `Page {page}` as `Page 4`: what a screen reader says for a page's button in a pagination, which shows the
     * number alone. [page] counts from one.
     */
    public fun page(page: Int): String = pageTemplate.replace(PAGE_PLACEHOLDER, number(page))

    /**
     * `Page {page} of {count}` as `Page 3 of 10`: where a pagination is, written between its two buttons where the
     * row is too narrow for the pages' numbers. [page] counts from one.
     *
     * It is worded so that no language needs the number to agree with the noun, which a template cannot do.
     *
     * @param count how many pages there are.
     */
    public fun pageOf(
        page: Int,
        count: Int
    ): String = pageOfTemplate
        .replace(PAGE_PLACEHOLDER, number(page))
        .replace(COUNT_PLACEHOLDER, number(count))

    /**
     * `Sort order {position}` as `Sort order 2`: what a screen reader says for a column's place among the columns a
     * table is in the order of, which the header shows as a number alone. [position] counts from one.
     */
    public fun sortOrder(position: Int): String = sortOrderTemplate.replace(POSITION_PLACEHOLDER, number(position))

    /**
     * `Select {label}` as `Select Order 4801`: what a screen reader says for the box that chooses the row named
     * [label], so that a column of such boxes can be told apart. A row without a name is [selectRow] alone.
     *
     * The name goes in as it is written, with no ending added to it, which a template could not get right in a
     * language that inflects.
     */
    public fun selectRow(label: String?): String =
        if (label == null) selectRow else selectRowTemplate.replace(LABEL_PLACEHOLDER, label)

    /**
     * `Details of {label}` as `Details of Order 4801`: what a screen reader says for the button that opens what the
     * row named [label] has under it. A row without a name is [rowDetails] alone.
     */
    public fun rowDetails(label: String?): String =
        if (label == null) rowDetails else rowDetailsTemplate.replace(LABEL_PLACEHOLDER, label)

    /**
     * `{first}–{last} of {count}` as `11–20 of 48`: which rows of how many a page of a table shows, for a table's
     * foot. [first] and [last] count from one.
     *
     * @param count how many rows the table has in all.
     */
    public fun rowRange(
        first: Int,
        last: Int,
        count: Int
    ): String = rowRangeTemplate
        .replace(FIRST_PLACEHOLDER, number(first))
        .replace(LAST_PLACEHOLDER, number(last))
        .replace(COUNT_PLACEHOLDER, number(count))

    /**
     * `{count} selected` as `3 selected`: how many rows of a table are chosen, for a bar of what can be done with
     * them.
     *
     * It is worded so that no language needs the number to agree with the noun, which a template cannot do.
     *
     * @param count how many rows are chosen.
     */
    public fun selectedCount(count: Int): String = selectedCountTemplate.replace(COUNT_PLACEHOLDER, number(count))

    /**
     * `Width of {label}` as `Width of City`: what a screen reader says for the end of the header of the column named
     * [label], where the column's width is changed. The width itself is said after it, as a number.
     */
    public fun columnWidth(label: String): String = columnWidthTemplate.replace(LABEL_PLACEHOLDER, label)

    /**
     * `From {label}` as `From Visits`: what a sankey calls a flow that comes into a node from the node named
     * [label].
     */
    public fun flowFrom(label: String): String = flowFromTemplate.replace(LABEL_PLACEHOLDER, label)

    /** `To {label}` as `To Sign-ups`: what a sankey calls a flow that goes out of a node to the node named [label]. */
    public fun flowTo(label: String): String = flowToTemplate.replace(LABEL_PLACEHOLDER, label)

    /** `{label} of the first` as `41.3% of the first`: a stage of a funnel as [share], written, of the first stage. */
    public fun shareOfFirst(share: String): String = shareOfFirstTemplate.replace(LABEL_PLACEHOLDER, share)

    /** `{label} of the previous` as `52.1% of the previous`: a stage of a funnel as [share] of the stage before it. */
    public fun shareOfPrevious(share: String): String = shareOfPreviousTemplate.replace(LABEL_PLACEHOLDER, share)

    /**
     * `+{count} more` as `+3 more`: what a list says in the place of the [count] rows it has no room for, as a
     * chart's tooltip does under those it shows.
     *
     * It is worded so that no language needs the number to agree with the noun, which a template cannot do.
     */
    public fun more(count: Int): String = moreTemplate.replace(COUNT_PLACEHOLDER, number(count))

    /**
     * `Enter the date as {pattern}` as `Enter the date as MM/DD/YYYY`: a date field's error for a date not whole.
     *
     * @param pattern the order the field takes a date in, as this language writes it: `MM/DD/YYYY`.
     */
    public fun dateFormat(pattern: String): String = dateFormatTemplate.replace(PATTERN_PLACEHOLDER, pattern)

    /**
     * `Choose a day from {start} to {end}` as `Choose a day from Oct 1, 2026 to Oct 31, 2026`: a date field's error for
     * a day outside [start] and [end], both written.
     */
    public fun dateBetween(
        start: String,
        end: String
    ): String = dateBetweenTemplate.replace(START_PLACEHOLDER, start).replace(END_PLACEHOLDER, end)

    /** `Choose {start} or a later day`: a date field's error for a day before [start], written, which has no last. */
    public fun dateFrom(start: String): String = dateFromTemplate.replace(START_PLACEHOLDER, start)

    /** `Choose {end} or an earlier day`: a date field's error for a day after [end], written, which has no first. */
    public fun dateUntil(end: String): String = dateUntilTemplate.replace(END_PLACEHOLDER, end)

    /**
     * `Enter the time as {pattern}` as `Enter the time as HH:MM`: a time field's error for a time not whole.
     *
     * @param pattern how the field takes a time, as this language writes it: `HH:MM`.
     */
    public fun timeFormat(pattern: String): String = timeFormatTemplate.replace(PATTERN_PLACEHOLDER, pattern)

    /**
     * `Choose a time from {start} to {end}` as `Choose a time from 09:00 to 18:00`: a time field's error for a time
     * outside [start] and [end], both written.
     */
    public fun timeBetween(
        start: String,
        end: String
    ): String = timeBetweenTemplate.replace(START_PLACEHOLDER, start).replace(END_PLACEHOLDER, end)

    /** `Choose {start} or a later time`: a time field's error for a time before [start], written, which has no last. */
    public fun timeFrom(start: String): String = timeFromTemplate.replace(START_PLACEHOLDER, start)

    /** `Choose {end} or an earlier time`: a time field's error for a time after [end], written, which has no first. */
    public fun timeUntil(end: String): String = timeUntilTemplate.replace(END_PLACEHOLDER, end)

    /**
     * `Files added: {count}` as `Files added: 2`: how many files a drop zone took, told to a screen reader.
     *
     * @param count how many files the drop zone took.
     */
    public fun filesAdded(count: Int): String = filesAddedTemplate.replace(COUNT_PLACEHOLDER, number(count))

    /**
     * `Removed, line {line}` as `Removed, line 4`: what a screen reader is told of a line a comparison took out.
     *
     * @param line the line's number in the text before, counted from one.
     */
    public fun diffRemoved(line: Int): String = diffRemovedTemplate.replace(LINE_PLACEHOLDER, number(line))

    /**
     * `Added, line {line}` as `Added, line 4`: what a screen reader is told of a line a comparison put in.
     *
     * @param line the line's number in the text after, counted from one.
     */
    public fun diffAdded(line: Int): String = diffAddedTemplate.replace(LINE_PLACEHOLDER, number(line))

    /**
     * `Unchanged lines: {count}` as `Unchanged lines: 42`: what a comparison's row of folded lines says.
     *
     * @param count how many lines the row holds.
     */
    public fun diffUnchangedLines(count: Int): String =
        diffUnchangedLinesTemplate.replace(COUNT_PLACEHOLDER, number(count))

    /**
     * `Added: {added}, removed: {removed}` as `Added: 12, removed: 4`: how many lines a comparison's changes put in and
     * took out, told to a screen reader.
     *
     * @param added how many lines the changes put in, those written otherwise among them.
     * @param removed how many lines they took out.
     */
    public fun diffSummary(
        added: Int,
        removed: Int
    ): String = diffSummaryTemplate
        .replace(ADDED_PLACEHOLDER, number(added))
        .replace(REMOVED_PLACEHOLDER, number(removed))

    /**
     * `Files not accepted: {count}` as `Files not accepted: 1`: how many it did not take.
     *
     * @param count how many files it did not take.
     */
    public fun filesRejected(count: Int): String = filesRejectedTemplate.replace(COUNT_PLACEHOLDER, number(count))

    /**
     * [bytes] as a file's size: `512 B`, `1.2 KB`, `34 MB`, and `1,2 KB` in Turkish. A size is counted by the
     * thousand, as Android counts it, and written with one digit after the mark under ten of
     * its kind and none from ten on; one that rounds up to a thousand of its kind is one of the next, `999999` being
     * `1 MB`. Sizes past the gigabytes are written in gigabytes.
     */
    public fun fileSize(bytes: Long): String {
        require(bytes >= 0) { "A file's size is no fewer than none bytes: $bytes" }
        if (bytes < BYTES_IN_A_KILOBYTE) return bytesTemplate.replace(NUMBER_PLACEHOLDER, decimal(bytes, 0))
        val kinds = listOf(kilobytesTemplate, megabytesTemplate, gigabytesTemplate)
        var kind = 0
        var size = bytes / BYTES_IN_A_KILOBYTE.toDouble()
        while (kind < kinds.lastIndex && round(size) >= BYTES_IN_A_KILOBYTE) {
            size /= BYTES_IN_A_KILOBYTE
            kind++
        }
        val places = if (size < SIZE_WITH_A_FRACTION) 1 else 0
        return kinds[kind].replace(NUMBER_PLACEHOLDER, decimal(size, places))
    }

    /**
     * `{first} to {last}` as `Mar to Jul`: a stretch from the thing named [first] to the one named [last], as the
     * part of a chart that is in view is said.
     */
    public fun range(
        first: String,
        last: String
    ): String = rangeTemplate.replace(FIRST_PLACEHOLDER, first).replace(LAST_PLACEHOLDER, last)

    /**
     * The short name of the month [month] of a year, counted from one for January: `Oct` for ten. A month before
     * the first is taken for January and one past the twelfth for December.
     */
    public fun month(month: Int): String = monthNames[(month - 1).coerceIn(0, MONTHS - 1)]

    /**
     * A day of a year without its year, in this language's order and digits: `Oct 13`, and `13 Eki` in Turkish.
     *
     * @param day the day of the month, from 1.
     * @param month the month, from 1 for January.
     */
    public fun dayMonth(
        day: Int,
        month: Int
    ): String = dayMonthTemplate.replace(DAY_PLACEHOLDER, number(day)).replace(MONTH_PLACEHOLDER, month(month))

    /**
     * A month of a year: `Oct 2026`.
     *
     * @param month the month, from 1 for January.
     * @param year the year.
     */
    public fun monthYear(
        month: Int,
        year: Int
    ): String = monthYearTemplate.replace(MONTH_PLACEHOLDER, month(month)).replace(YEAR_PLACEHOLDER, number(year))

    /**
     * A day: `Oct 13, 2026`, and `13 Eki 2026` in Turkish.
     *
     * @param day the day of the month, from 1.
     * @param month the month, from 1 for January.
     * @param year the year.
     */
    public fun date(
        day: Int,
        month: Int,
        year: Int
    ): String = dateTemplate
        .replace(DAY_PLACEHOLDER, number(day))
        .replace(MONTH_PLACEHOLDER, month(month))
        .replace(YEAR_PLACEHOLDER, number(year))

    /**
     * A time of day by a clock of twenty-four hours, each part in two digits of this language's: `09:05`, and
     * `09:05:07` where [second] is given.
     *
     * @param hour the hour, from 0 to 23.
     * @param minute the minute, from 0 to 59.
     */
    public fun clock(
        hour: Int,
        minute: Int,
        second: Int? = null
    ): String = listOfNotNull(hour, minute, second).joinToString(":") { number(it).padStart(2, digits.first()) }

    /**
     * A time of day in this language's digits, the hour [hour] counted by a clock of twenty-four: by twenty-four hours
     * where [is24Hour], as [clock] writes it, `22:05`; by twelve where not, the hour in no more digits than it has and
     * the half of the day after it or before it as [twelveHourTemplate] puts it, `10:05 PM`, and `ÖS 10:05` in Turkish.
     * Which clock is the caller's to say: a time picker's `is24Hour`.
     *
     * @param minute the minute, from 0 to 59.
     * @param second the second, from 0 to 59, written after the minute where it is given.
     */
    public fun time(
        hour: Int,
        minute: Int,
        second: Int? = null,
        is24Hour: Boolean
    ): String {
        if (is24Hour) return clock(hour, minute, second)
        val ofHalf = hour.mod(HOURS_IN_A_HALF_DAY).let { if (it == 0) HOURS_IN_A_HALF_DAY else it }
        val rest = listOfNotNull(minute, second).joinToString("") { ":" + number(it).padStart(2, digits.first()) }
        return twelveHourTemplate
            .replace(TIME_PLACEHOLDER, number(ofHalf) + rest)
            .replace(PERIOD_PLACEHOLDER, if (hour.mod(HOURS_IN_A_DAY) < HOURS_IN_A_HALF_DAY) am else pm)
    }

    /**
     * The full name of the month [month] of a year, counted from one for January: `October` for ten. A month before
     * the first is taken for January and one past the twelfth for December, as [month] takes them.
     */
    public fun longMonth(month: Int): String = longMonthNames[(month - 1).coerceIn(0, MONTHS - 1)]

    /**
     * The full name of the day of the week [dayOfWeek], as ISO 8601 numbers the days: `Monday` for one and `Sunday`
     * for seven. The days go round as the weeks do: eight is a Monday again, and nought a Sunday.
     */
    public fun weekday(dayOfWeek: Int): String = weekdayNames[(dayOfWeek - 1).mod(DAYS_IN_A_WEEK)]

    /** The short name a calendar writes over the column of the day of the week [dayOfWeek]: `Mo` for one. */
    public fun shortWeekday(dayOfWeek: Int): String = shortWeekdayNames[(dayOfWeek - 1).mod(DAYS_IN_A_WEEK)]

    /**
     * A month of a year by the month's full name: `October 2026`, a calendar's title.
     *
     * @param month the month, from 1 for January.
     * @param year the year.
     */
    public fun longMonthYear(
        month: Int,
        year: Int
    ): String = longMonthYearTemplate
        .replace(MONTH_PLACEHOLDER, longMonth(month))
        .replace(YEAR_PLACEHOLDER, number(year))

    /**
     * A day said in full, with the day of the week it falls on: `Saturday, October 17, 2026`, and `17 Ekim 2026
     * Cumartesi` in Turkish. What a screen reader hears a calendar's day as.
     *
     * @throws IllegalArgumentException where the three are not a day of the calendar.
     * @param day the day of the month, from 1.
     * @param month the month, from 1 for January.
     * @param year the year.
     */
    public fun longDate(
        day: Int,
        month: Int,
        year: Int
    ): String = longDateTemplate
        .replace(WEEKDAY_PLACEHOLDER, weekday(PantrixDate(year, month, day).dayOfWeek))
        .replace(DAY_PLACEHOLDER, number(day))
        .replace(MONTH_PLACEHOLDER, longMonth(month))
        .replace(YEAR_PLACEHOLDER, number(year))

    /**
     * A day written with its month's full name and no day of the week: `October 28, 2026`, and `28 Ekim 2026` in
     * Turkish. What a title or a card shows a date as, where [longDate] would say its weekday too.
     *
     * @param day the day of the month, from 1.
     * @param month the month, from 1 for January.
     * @param year the year.
     */
    public fun fullDate(
        day: Int,
        month: Int,
        year: Int
    ): String = fullDateTemplate
        .replace(DAY_PLACEHOLDER, number(day))
        .replace(MONTH_PLACEHOLDER, longMonth(month))
        .replace(YEAR_PLACEHOLDER, number(year))

    /**
     * [items] in a sentence, as the language joins names: `a`, `a and b`, `a, b, and c`, and `a, b ve c` in Turkish;
     * with [ListConjunction.Or], `a, b, or c` and `a, b veya c`. An empty list is an empty text.
     *
     * @param items the names, in the order they are said.
     * @param conjunction whether the sentence means all of the names or one of them.
     */
    public fun list(
        items: List<String>,
        conjunction: ListConjunction = ListConjunction.And
    ): String {
        val or = conjunction == ListConjunction.Or
        return when (items.size) {
            0 -> {
                ""
            }

            1 -> {
                items.single()
            }

            2 -> {
                (if (or) listOrPairTemplate else listPairTemplate)
                    .replace(FIRST_PLACEHOLDER, items[0])
                    .replace(SECOND_PLACEHOLDER, items[1])
            }

            else -> {
                (if (or) listOrEndTemplate else listEndTemplate)
                    .replace(REST_PLACEHOLDER, items.dropLast(1).joinToString(listSeparator))
                    .replace(LAST_PLACEHOLDER, items.last())
            }
        }
    }

    /**
     * [items] in a sentence with the [more] names it does not say counted at its end: `a, b, and 3 more`, `a, b ve 3
     * tane daha` in Turkish. Where [more] is nought it is [list] alone.
     *
     * @param items the names that are said, in their order.
     * @param more how many names there are besides them.
     * @param conjunction whether the sentence means all of the names or one of them.
     */
    public fun listWithMore(
        items: List<String>,
        more: Int,
        conjunction: ListConjunction = ListConjunction.And
    ): String = if (more > 0) {
        list(items + othersTemplate.replace(COUNT_PLACEHOLDER, number(more)), conjunction)
    } else {
        list(items, conjunction)
    }

    /** The built-in packs, and [forLocale] to pick one. */
    public companion object {
        /**
         * Falls back to English for any language without a pack.
         *
         * Falling back is deliberate: an untranslated screen reader announcement is recoverable,
         * an empty one is not.
         *
         * @param locale the locale whose language the pack is wanted for: its primary subtag alone counts.
         */
        public fun forLocale(locale: PantrixLocale): PantrixStrings = when (locale.language) {
            "tr" -> Turkish
            "ar" -> Arabic
            else -> English
        }

        /** Pantrix's words in Arabic. */
        public val Arabic: PantrixStrings = PantrixStrings(
            loading = "جارٍ التحميل",
            on = "مفعّل",
            off = "معطّل",
            indeterminate = "محدد جزئيًا",
            invalidInput = "إدخال غير صالح",
            required = "مطلوب",
            close = "إغلاق",
            clear = "مسح",
            characterCountTemplate = "الأحرف المُدخلة: {count} من {max}",
            showPassword = "إظهار كلمة المرور",
            hidePassword = "إخفاء كلمة المرور",
            removeTemplate = "إزالة {label}",
            noOptions = "لا توجد خيارات",
            noMatches = "لا توجد نتائج مطابقة",
            search = "بحث",
            back = "رجوع",
            expanded = "موسّع",
            collapsed = "مطوي",
            breadcrumb = "مسار التنقل",
            currentPage = "الصفحة الحالية",
            showFullPath = "إظهار المسار الكامل",
            previousSlide = "الشريحة السابقة",
            nextSlide = "الشريحة التالية",
            slidePositionTemplate = "الشريحة {position} من {count}",
            pauseSlides = "إيقاف الشرائح مؤقتًا",
            playSlides = "تشغيل الشرائح",
            itemCountTemplate = "عدد العناصر: {count}",
            jsonUnreadableTemplate = "تعذّرت قراءة JSON: السطر {line}، العمود {column}",
            copy = "نسخ",
            copied = "تم النسخ",
            levelTemplate = "المستوى {level}",
            pagination = "ترقيم الصفحات",
            previousPage = "الصفحة السابقة",
            nextPage = "الصفحة التالية",
            pageTemplate = "الصفحة {page}",
            pageOfTemplate = "الصفحة {page} من {count}",
            firstPage = "الصفحة الأولى",
            lastPage = "الصفحة الأخيرة",
            perPage = "لكل صفحة",
            goToPage = "الانتقال إلى الصفحة",
            sortedAscending = "مرتب تصاعديًا",
            sortedDescending = "مرتب تنازليًا",
            notSorted = "غير مرتب",
            sortOrderTemplate = "ترتيب الفرز {position}",
            selectRow = "تحديد الصف",
            selectRowTemplate = "تحديد {label}",
            selectAllRows = "تحديد كل الصفوف",
            rowDetails = "التفاصيل",
            rowDetailsTemplate = "تفاصيل {label}",
            noRows = "لا توجد صفوف",
            rowRangeTemplate = "{first}–{last} من {count}",
            selectedCountTemplate = "تم تحديد {count}",
            columnWidthTemplate = "عرض {label}",
            chart = "مخطط",
            flowFromTemplate = "من {label}",
            flowToTemplate = "إلى {label}",
            shareOfFirstTemplate = "{label} من الأولى",
            shareOfPreviousTemplate = "{label} من السابقة",
            openingValue = "الافتتاح",
            highestValue = "الأعلى",
            lowestValue = "الأدنى",
            closingValue = "الإغلاق",
            zoomIn = "تكبير",
            zoomOut = "تصغير",
            resetZoom = "إعادة ضبط التكبير",
            scrollBack = "تمرير للخلف",
            scrollForward = "تمرير للأمام",
            rangeInView = "النطاق المعروض",
            rangeTemplate = "من {first} إلى {last}",
            exportChart = "تصدير",
            noData = "لا توجد بيانات",
            total = "المجموع",
            others = "أخرى",
            today = "اليوم",
            commands = "الأوامر",
            searchCommands = "البحث في الأوامر",
            chooseFiles = "اختر ملفات",
            orDropHere = "أو أفلتها هنا",
            dropToAdd = "أفلت للإضافة",
            filesAddedTemplate = "الملفات المضافة: {count}",
            filesRejectedTemplate = "الملفات غير المقبولة: {count}",
            bytesTemplate = "{number} بايت",
            kilobytesTemplate = "{number} كيلوبايت",
            megabytesTemplate = "{number} ميغابايت",
            gigabytesTemplate = "{number} غيغابايت",
            moreTemplate = "+{count} أخرى",
            // Arabic names a month the same way, short or in full.
            monthNames = ARABIC_MONTHS,
            longMonthNames = ARABIC_MONTHS,
            weekdayNames = listOf("الاثنين", "الثلاثاء", "الأربعاء", "الخميس", "الجمعة", "السبت", "الأحد"),
            // A calendar writes a day over its column by one letter of its name.
            shortWeekdayNames = listOf("ن", "ث", "ر", "خ", "ج", "س", "ح"),
            longDateTemplate = "{weekday}، {day} {month} {year}",
            previousMonth = "الشهر السابق",
            nextMonth = "الشهر التالي",
            chooseYear = "اختر السنة",
            rangeStart = "بداية النطاق",
            inRange = "ضمن النطاق",
            rangeEnd = "نهاية النطاق",
            hour = "الساعة",
            minute = "الدقيقة",
            period = "ص/م",
            am = "ص",
            pm = "م",
            timeWords = PantrixTimeWords.Arabic,
            quickSelect = "اختيار سريع",
            dateQuickSelect = "اختيار سريع للتاريخ",
            commonlyUsed = "الأكثر استخدامًا",
            recentlyUsed = "المستخدمة مؤخرًا",
            lastTime = "آخر",
            nextTime = "القادم",
            apply = "تطبيق",
            update = "تحديث",
            refresh = "إعادة تحميل",
            previousTimeWindow = "الفترة الزمنية السابقة",
            nextTimeWindow = "الفترة الزمنية التالية",
            absoluteTime = "مطلق",
            relativeTime = "نسبي",
            nowTime = "الآن",
            nowTimeExplained = "ضبط الوقت على الآن يعني أنه عند كل تحديث يُضبط هذا الوقت على وقت التحديث.",
            setStartToNow = "اضبط تاريخ البدء ووقته على الآن",
            setEndToNow = "اضبط تاريخ الانتهاء ووقته على الآن",
            startDate = "تاريخ البدء",
            endDate = "تاريخ الانتهاء",
            needsUpdating = "يحتاج إلى تحديث",
            invalidDate = "تاريخ غير صالح",
            showDates = "إظهار التواريخ",
            thisWeek = "هذا الأسبوع",
            thisMonth = "هذا الشهر",
            thisYear = "هذا العام",
            yesterday = "أمس",
            weekToDate = "من بداية الأسبوع حتى الآن",
            monthToDate = "من بداية الشهر حتى الآن",
            yearToDate = "من بداية العام حتى الآن",
            timeTense = "اتجاه الوقت",
            timeValue = "قيمة الوقت",
            timeUnit = "وحدة الوقت",
            autoRefresh = "تحديث تلقائي",
            refreshEvery = "التحديث كل",
            timeZone = "المنطقة الزمنية",
            secondsShort = "ث",
            minutesShort = "د",
            hoursShort = "س",
            dayLetters = "يوم",
            monthLetters = "شهر",
            yearLetters = "سنة",
            day = "يوم",
            month = "شهر",
            year = "سنة",
            openCalendar = "فتح التقويم",
            dateFormatTemplate = "اكتب التاريخ بالشكل {pattern}",
            noSuchDay = "لا يوجد يوم كهذا",
            dayNotAllowed = "لا يمكن اختيار هذا اليوم",
            dateBetweenTemplate = "اختر يومًا من {start} إلى {end}",
            dateFromTemplate = "اختر {start} أو يومًا بعده",
            dateUntilTemplate = "اختر {end} أو يومًا قبله",
            hourLetters = "ساعة",
            minuteLetters = "دقيقة",
            chooseTime = "اختيار الوقت",
            timeFormatTemplate = "اكتب الوقت بالشكل {pattern}",
            noSuchTime = "لا يوجد وقت كهذا",
            timeBetweenTemplate = "اختر وقتًا من {start} إلى {end}",
            timeFromTemplate = "اختر {start} أو وقتًا بعده",
            timeUntilTemplate = "اختر {end} أو وقتًا قبله",
            listWidth = "عرض القائمة",
            supportingPaneWidth = "عرض اللوحة الداعمة",
            diagnostics = "التشخيص",
            findingCountTemplate = "النتائج: {count}",
            notOnScreen = "ليس على الشاشة",
            moreActions = "إجراءات أخرى",
            overLimitTemplate = "تجاوز الحد بمقدار {count}",
            tooLong = "النص طويل جدًا",
            replace = "استبدال",
            replaceAll = "استبدال الكل",
            matchCase = "مطابقة حالة الأحرف",
            wholeWord = "كلمة كاملة",
            regularExpression = "تعبير نمطي",
            previousMatch = "المطابقة السابقة",
            nextMatch = "المطابقة التالية",
            matchPositionTemplate = "{position} من {count}",
            matchCountTemplate = "عدد المطابقات: {count}",
            invalidRegularExpression = "تعبير نمطي غير صالح",
            indent = "زيادة المسافة البادئة",
            undo = "تراجع",
            redo = "إعادة",
            caretLeft = "انتقل يسارًا",
            caretRight = "انتقل يمينًا",
            caretUp = "انتقل لأعلى",
            caretDown = "انتقل لأسفل",
            codeEditor = "محرر الشيفرة",
            codeEditorKeysTemplate = "{label}. يضيف Tab مسافة بادئة. للخروج اضغط Escape ثم Tab.",
            paneSize = "حجم اللوحة",
            fitToView = "ملاءمة للعرض",
            itemPositionTemplate = "{position} من {count}",
            statusBar = "الحالة",
            diffRemovedTemplate = "محذوف، السطر {line}",
            diffAddedTemplate = "مضاف، السطر {line}",
            diffUnchangedLinesTemplate = "أسطر دون تغيير: {count}",
            diffSummaryTemplate = "المضاف: {added}، المحذوف: {removed}",
            diffNoChanges = "لا تغييرات",
            diffChange = "تغيير",
            fullDateTemplate = "{day} {month} {year}",
            listPairTemplate = "{first} و{second}",
            listSeparator = "، ",
            listEndTemplate = "{rest}، و{last}",
            listOrPairTemplate = "{first} أو {second}",
            listOrEndTemplate = "{rest} أو {last}",
            othersTemplate = "{count} أخرى",
            unsaved = "غير محفوظ",
            searching = "جارٍ البحث",
            optional = "اختياري",
            cancel = "إلغاء",
            dayMonthTemplate = "{day} {month}",
            dateTemplate = "{day} {month} {year}",
            digits = "٠١٢٣٤٥٦٧٨٩",
            // Arabic's own marks for a fraction and for a group, and its percent sign with the mark after it that
            // keeps the sign on the number's side where the words around it run the other way.
            decimalSeparator = "\u066B",
            groupSeparator = "\u066C",
            percentTemplate = "{number}\u066A\u061C",
            thousandsTemplate = "{number}\u00A0ألف",
            millionsTemplate = "{number}\u00A0مليون",
            billionsTemplate = "{number}\u00A0مليار",
            trillionsTemplate = "{number}\u00A0ترليون"
        )

        /** Pantrix's words in Turkish. */
        public val Turkish: PantrixStrings = PantrixStrings(
            loading = "Yükleniyor",
            on = "Açık",
            off = "Kapalı",
            indeterminate = "Kısmen seçili",
            invalidInput = "Geçersiz giriş",
            required = "Zorunlu",
            close = "Kapat",
            clear = "Temizle",
            characterCountTemplate = "Girilen karakter sayısı: {count}, en fazla {max}",
            showPassword = "Şifreyi göster",
            hidePassword = "Şifreyi gizle",
            removeTemplate = "{label} öğesini kaldır",
            noOptions = "Seçenek yok",
            noMatches = "Eşleşme yok",
            search = "Ara",
            back = "Geri",
            expanded = "Genişletildi",
            collapsed = "Daraltıldı",
            breadcrumb = "Gezinti yolu",
            currentPage = "Geçerli sayfa",
            showFullPath = "Tüm yolu göster",
            previousSlide = "Önceki slayt",
            nextSlide = "Sonraki slayt",
            slidePositionTemplate = "Slayt {position} / {count}",
            pauseSlides = "Slaytları duraklat",
            playSlides = "Slaytları oynat",
            itemCountTemplate = "Öğe sayısı: {count}",
            jsonUnreadableTemplate = "JSON okunamadı: satır {line}, sütun {column}",
            copy = "Kopyala",
            copied = "Kopyalandı",
            levelTemplate = "Düzey {level}",
            pagination = "Sayfalama",
            previousPage = "Önceki sayfa",
            nextPage = "Sonraki sayfa",
            pageTemplate = "Sayfa {page}",
            pageOfTemplate = "Sayfa {page} / {count}",
            firstPage = "İlk sayfa",
            lastPage = "Son sayfa",
            perPage = "Sayfa başına",
            goToPage = "Sayfaya git",
            sortedAscending = "Artan sıralı",
            sortedDescending = "Azalan sıralı",
            notSorted = "Sıralı değil",
            sortOrderTemplate = "Sıralama önceliği {position}",
            selectRow = "Satırı seç",
            selectRowTemplate = "{label} satırını seç",
            selectAllRows = "Tüm satırları seç",
            rowDetails = "Ayrıntılar",
            rowDetailsTemplate = "{label} ayrıntıları",
            noRows = "Satır yok",
            rowRangeTemplate = "{first}–{last} / {count}",
            selectedCountTemplate = "{count} seçili",
            columnWidthTemplate = "{label} genişliği",
            chart = "Grafik",
            flowFromTemplate = "Kaynak: {label}",
            flowToTemplate = "Hedef: {label}",
            shareOfFirstTemplate = "ilk aşamaya göre {label}",
            shareOfPreviousTemplate = "öncekine göre {label}",
            openingValue = "Açılış",
            highestValue = "En yüksek",
            lowestValue = "En düşük",
            closingValue = "Kapanış",
            zoomIn = "Yakınlaştır",
            zoomOut = "Uzaklaştır",
            resetZoom = "Yakınlaştırmayı sıfırla",
            scrollBack = "Geri kaydır",
            scrollForward = "İleri kaydır",
            rangeInView = "Görünen aralık",
            rangeTemplate = "{first} – {last}",
            exportChart = "Dışa aktar",
            noData = "Veri yok",
            total = "Toplam",
            others = "Diğer",
            today = "Bugün",
            commands = "Komutlar",
            searchCommands = "Komutlarda ara",
            chooseFiles = "Dosya seçin",
            orDropHere = "ya da buraya bırakın",
            dropToAdd = "Eklemek için bırakın",
            filesAddedTemplate = "Eklenen dosya: {count}",
            filesRejectedTemplate = "Kabul edilmeyen dosya: {count}",
            // A kilobyte and the larger kinds are written in Turkish as in English: 1,2 KB.
            bytesTemplate = "{number} bayt",
            moreTemplate = "+{count} daha",
            monthNames = listOf("Oca", "Şub", "Mar", "Nis", "May", "Haz", "Tem", "Ağu", "Eyl", "Eki", "Kas", "Ara"),
            longMonthNames = listOf(
                "Ocak",
                "Şubat",
                "Mart",
                "Nisan",
                "Mayıs",
                "Haziran",
                "Temmuz",
                "Ağustos",
                "Eylül",
                "Ekim",
                "Kasım",
                "Aralık"
            ),
            weekdayNames = listOf("Pazartesi", "Salı", "Çarşamba", "Perşembe", "Cuma", "Cumartesi", "Pazar"),
            shortWeekdayNames = listOf("Pt", "Sa", "Ça", "Pe", "Cu", "Ct", "Pz"),
            longDateTemplate = "{day} {month} {year} {weekday}",
            previousMonth = "Önceki ay",
            nextMonth = "Sonraki ay",
            chooseYear = "Yıl seçin",
            rangeStart = "Aralığın başı",
            inRange = "Aralıkta",
            rangeEnd = "Aralığın sonu",
            hour = "Saat",
            minute = "Dakika",
            period = "ÖÖ/ÖS",
            am = "ÖÖ",
            pm = "ÖS",
            twelveHourTemplate = "{period} {time}",
            timeWords = PantrixTimeWords.Turkish,
            quickSelect = "Hızlı seçim",
            dateQuickSelect = "Tarih hızlı seçimi",
            commonlyUsed = "Sık kullanılanlar",
            recentlyUsed = "Son kullanılanlar",
            lastTime = "Son",
            nextTime = "Önümüzdeki",
            apply = "Uygula",
            update = "Güncelle",
            refresh = "Yenile",
            previousTimeWindow = "Önceki zaman aralığı",
            nextTimeWindow = "Sonraki zaman aralığı",
            absoluteTime = "Mutlak",
            relativeTime = "Göreli",
            nowTime = "Şimdi",
            nowTimeExplained = "Zamanı şimdiye ayarlamak, her yenilemede bu zamanın yenilemenin anı olması demektir.",
            setStartToNow = "Başlangıç tarihini ve saatini şimdiye ayarla",
            setEndToNow = "Bitiş tarihini ve saatini şimdiye ayarla",
            startDate = "Başlangıç tarihi",
            endDate = "Bitiş tarihi",
            needsUpdating = "Güncellenmeli",
            invalidDate = "Geçersiz tarih",
            showDates = "Tarihleri göster",
            thisWeek = "Bu hafta",
            thisMonth = "Bu ay",
            thisYear = "Bu yıl",
            yesterday = "Dün",
            weekToDate = "Haftanın başından bugüne",
            monthToDate = "Ayın başından bugüne",
            yearToDate = "Yılın başından bugüne",
            timeTense = "Zamanın yönü",
            timeValue = "Zamanın miktarı",
            timeUnit = "Zamanın birimi",
            autoRefresh = "Otomatik yenileme",
            refreshEvery = "Yenileme aralığı",
            timeZone = "Saat dilimi",
            secondsShort = "sn",
            minutesShort = "dk",
            hoursShort = "sa",
            dayLetters = "GG",
            monthLetters = "AA",
            yearLetters = "YYYY",
            day = "Gün",
            month = "Ay",
            year = "Yıl",
            openCalendar = "Takvimi aç",
            dateFormatTemplate = "Tarih {pattern} biçiminde olmalı",
            noSuchDay = "Böyle bir gün yok",
            dayNotAllowed = "Bu gün seçilemez",
            dateBetweenTemplate = "{start} ile {end} arasında bir gün seçin",
            dateFromTemplate = "{start} ya da sonrasında bir gün seçin",
            dateUntilTemplate = "{end} ya da öncesinde bir gün seçin",
            hourLetters = "SS",
            minuteLetters = "DD",
            chooseTime = "Saati seç",
            timeFormatTemplate = "Saat {pattern} biçiminde olmalı",
            noSuchTime = "Böyle bir saat yok",
            timeBetweenTemplate = "{start} ile {end} arasında bir saat seçin",
            timeFromTemplate = "{start} ya da sonrasında bir saat seçin",
            timeUntilTemplate = "{end} ya da öncesinde bir saat seçin",
            listWidth = "Liste genişliği",
            supportingPaneWidth = "Destek paneli genişliği",
            diagnostics = "Tanılama",
            findingCountTemplate = "Bulgular: {count}",
            notOnScreen = "Ekranda değil",
            moreActions = "Diğer eylemler",
            overLimitTemplate = "{count} karakter fazla",
            tooLong = "Çok uzun",
            replace = "Değiştir",
            replaceAll = "Tümünü değiştir",
            matchCase = "Büyük-küçük harfe duyarlı",
            wholeWord = "Tam sözcük",
            regularExpression = "Düzenli ifade",
            previousMatch = "Önceki eşleşme",
            nextMatch = "Sonraki eşleşme",
            matchPositionTemplate = "{position} / {count}",
            matchCountTemplate = "Eşleşme sayısı: {count}",
            invalidRegularExpression = "Geçersiz düzenli ifade",
            indent = "Girinti ekle",
            undo = "Geri al",
            redo = "Yinele",
            caretLeft = "Sola git",
            caretRight = "Sağa git",
            caretUp = "Yukarı git",
            caretDown = "Aşağı git",
            codeEditor = "Kod düzenleyici",
            codeEditorKeysTemplate = "{label}. Tab girinti ekler. Çıkmak için Escape'e, sonra Tab'a basın.",
            paneSize = "Bölme boyutu",
            fitToView = "Görünüme sığdır",
            itemPositionTemplate = "{count} öğeden {position}.",
            statusBar = "Durum",
            diffRemovedTemplate = "Çıkan, satır {line}",
            diffAddedTemplate = "Eklenen, satır {line}",
            diffUnchangedLinesTemplate = "Değişmeyen satır: {count}",
            diffSummaryTemplate = "Eklenen: {added}, çıkan: {removed}",
            diffNoChanges = "Değişiklik yok",
            diffChange = "Değişiklik",
            fullDateTemplate = "{day} {month} {year}",
            listPairTemplate = "{first} ve {second}",
            listSeparator = ", ",
            listEndTemplate = "{rest} ve {last}",
            listOrPairTemplate = "{first} veya {second}",
            listOrEndTemplate = "{rest} veya {last}",
            othersTemplate = "{count} tane daha",
            unsaved = "Kaydedilmedi",
            searching = "Aranıyor",
            optional = "İsteğe bağlı",
            cancel = "Vazgeç",
            dayMonthTemplate = "{day} {month}",
            dateTemplate = "{day} {month} {year}",
            decimalSeparator = ",",
            groupSeparator = ".",
            percentTemplate = "%{number}",
            // A space that no line breaks at, between the number and what it is counted in.
            thousandsTemplate = "{number}\u00A0B",
            millionsTemplate = "{number}\u00A0Mn",
            billionsTemplate = "{number}\u00A0Mr",
            trillionsTemplate = "{number}\u00A0Tn"
        )

        /**
         * English: every field's own default. A pack of another language names each field, and one it leaves out
         * is said in English.
         */
        public val English: PantrixStrings = PantrixStrings()
    }
}

/**
 * The components' own words in effect, which `PantrixTheme` provides: what `PantrixTheme.strings` reads. Outside a
 * theme, [PantrixStrings.English].
 */
public val LocalPantrixStrings: ProvidableCompositionLocal<PantrixStrings> =
    staticCompositionLocalOf { PantrixStrings.English }

internal const val WESTERN_DIGITS = "0123456789"
internal const val NUMBER_PLACEHOLDER = "{number}"

/** How many bytes are a kilobyte, and how many of a kind are one of the next: a thousand, as a file's size counts. */
private const val BYTES_IN_A_KILOBYTE = 1000L

/** The size of its kind under which a file's size is written with a digit after the mark: `9.5 MB`, then `10 MB`. */
private const val SIZE_WITH_A_FRACTION = 10.0
private const val DIGITS = 10
private const val COUNT_PLACEHOLDER = "{count}"
private const val PAGE_PLACEHOLDER = "{page}"
private const val MAX_PLACEHOLDER = "{max}"
private const val LABEL_PLACEHOLDER = "{label}"
private const val POSITION_PLACEHOLDER = "{position}"
private const val LINE_PLACEHOLDER = "{line}"
private const val ADDED_PLACEHOLDER = "{added}"
private const val REMOVED_PLACEHOLDER = "{removed}"
private const val COLUMN_PLACEHOLDER = "{column}"
private const val LEVEL_PLACEHOLDER = "{level}"
private const val FIRST_PLACEHOLDER = "{first}"
private const val LAST_PLACEHOLDER = "{last}"
private const val SECOND_PLACEHOLDER = "{second}"
private const val REST_PLACEHOLDER = "{rest}"
private const val DAY_PLACEHOLDER = "{day}"
private const val MONTH_PLACEHOLDER = "{month}"
private const val YEAR_PLACEHOLDER = "{year}"
private const val WEEKDAY_PLACEHOLDER = "{weekday}"
private const val TIME_PLACEHOLDER = "{time}"
private const val PERIOD_PLACEHOLDER = "{period}"
private const val PATTERN_PLACEHOLDER = "{pattern}"
private const val START_PLACEHOLDER = "{start}"
private const val END_PLACEHOLDER = "{end}"
private const val HOURS_IN_A_HALF_DAY = 12
private const val HOURS_IN_A_DAY = 24

/** The months of a year. */
private const val MONTHS = 12
private val ENGLISH_MONTHS = listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")
private val ENGLISH_LONG_MONTHS = listOf(
    "January",
    "February",
    "March",
    "April",
    "May",
    "June",
    "July",
    "August",
    "September",
    "October",
    "November",
    "December"
)

/** The months as Arabic names them in Egypt and the Gulf, short or in full: the Gregorian names, not the Levant's. */
private val ARABIC_MONTHS = listOf(
    "يناير",
    "فبراير",
    "مارس",
    "أبريل",
    "مايو",
    "يونيو",
    "يوليو",
    "أغسطس",
    "سبتمبر",
    "أكتوبر",
    "نوفمبر",
    "ديسمبر"
)

/** How many days a week has: ISO 8601 numbers them from 1, Monday, to 7, Sunday. */
private const val DAYS_IN_A_WEEK = 7
private val ENGLISH_WEEKDAYS = listOf("Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday")
private val ENGLISH_SHORT_WEEKDAYS = listOf("Mo", "Tu", "We", "Th", "Fr", "Sa", "Su")
