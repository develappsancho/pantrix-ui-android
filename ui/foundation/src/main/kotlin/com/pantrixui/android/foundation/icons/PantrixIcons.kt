package com.pantrixui.android.foundation.icons

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathBuilder
import androidx.compose.ui.graphics.vector.PathNode
import androidx.compose.ui.graphics.vector.group
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * The icons a component library cannot do without, as [ImageVector]s: a select's chevron, a dialog's close, an alert's
 * status marks. Without them those components are broken, not unstyled, and an alert whose tone only its colour tells
 * says nothing to anyone who cannot see the colour (WCAG 1.4.1). A few more are for an app's own screens: [Inbox],
 * [Star], [Folder], [Person], [Search] and [Copy]. [Eye] and [EyeOff] are a secure text field's: the button that shows
 * what was typed, and hides it again. [Pause] and [Play] are a carousel's: the button that stops what turns by itself,
 * and lets it turn again. [Download] is a chart's: the button that takes it out of the app as a file. [Upload] and
 * [File] are a drop zone's: the zone that takes a file into the app, and a file it took. [Calendar] and [Clock] are a
 * date's and a time's: the fields and the buttons that open a calendar and a time picker. [Image] and [ExternalLink]
 * are a value's: a picture, and a link that opens outside the app. The rest are an app's own: [ChevronUp] for the
 * previous of a search's matches as [ChevronDown] is the next, [Code] for what is written in a language, [Settings],
 * [Sun] and [Moon] for a light and a dark appearance, [Clipboard] for a paste, [History] for what was opened before,
 * [Delete] and [Share].
 *
 * Nine are drawn filled as well, for the destination an app is at in a navigation bar or a rail, whose others are
 * outlined: [Home], [Bell], [Grid], [Inbox], [Star], [Folder], [Person], [Calendar] and [Settings], each with `Filled`
 * after its name. [all] lists the whole set.
 *
 * Drawn on a 24-unit grid with a 2-unit stroke, round at its ends and corners, the geometry most icon sets use, so an
 * app's own icons sit beside these without looking a different weight. Every path is black: `PantrixIcon` tints the
 * whole icon in the colour it resolves, the content colour of where it sits unless it is given one.
 *
 * The six that point back or forward set [ImageVector.autoMirror] and flip in right-to-left layouts:
 * [ChevronForward], [ChevronBack], [FirstPage], [LastPage], [ArrowBack] and [ArrowForward]. The rest never do: a
 * tick, a lens or a turn to the right reads the same in every language, and so does [Play], which is drawn as a
 * player's button is everywhere. [Code] does not either: code is written from the left in every language.
 */
@Suppress("LargeClass", "TooManyFunctions") // One set of icons on one grid, each a few lines drawn by the same pens.
public object PantrixIcons {
    /** Confirmation. Symmetrical in meaning, so it never mirrors. */
    public val Check: ImageVector = icon("Check") {
        stroke {
            moveTo(5f, 12.5f)
            lineTo(10f, 17.5f)
            lineTo(19f, 6.5f)
        }
    }

    /** Closing or dismissing: a dialog, a sheet, a chip. */
    public val Close: ImageVector = icon("Close") {
        stroke {
            moveTo(6f, 6f)
            lineTo(18f, 18f)
            moveTo(18f, 6f)
            lineTo(6f, 18f)
        }
    }

    /** What opens below: a select's or an accordion's chevron. Never mirrors. */
    public val ChevronDown: ImageVector = icon("ChevronDown") {
        stroke {
            moveTo(6f, 9.5f)
            lineTo(12f, 15.5f)
            lineTo(18f, 9.5f)
        }
    }

    /** Points along the reading direction, so it mirrors in RTL. */
    public val ChevronForward: ImageVector = icon("ChevronForward", autoMirror = true) {
        stroke {
            moveTo(9.5f, 6f)
            lineTo(15.5f, 12f)
            lineTo(9.5f, 18f)
        }
    }

    /** Points against the reading direction, so it mirrors in RTL: a pagination's previous page. */
    public val ChevronBack: ImageVector = icon("ChevronBack", autoMirror = true) {
        stroke {
            moveTo(14.5f, 6f)
            lineTo(8.5f, 12f)
            lineTo(14.5f, 18f)
        }
    }

    /** Back to where a row of pages starts: [ChevronBack] against a bar, a pagination's first page. Mirrors in RTL. */
    public val FirstPage: ImageVector = icon("FirstPage", autoMirror = true) {
        stroke {
            moveTo(7f, 6f)
            lineTo(7f, 18f)
            moveTo(17f, 6f)
            lineTo(11f, 12f)
            lineTo(17f, 18f)
        }
    }

    /** On to where a row of pages ends: [ChevronForward] against a bar, a pagination's last page. Mirrors in RTL. */
    public val LastPage: ImageVector = icon("LastPage", autoMirror = true) {
        stroke {
            moveTo(17f, 6f)
            lineTo(17f, 18f)
            moveTo(7f, 6f)
            lineTo(13f, 12f)
            lineTo(7f, 18f)
        }
    }

    /** Back to the previous screen, as Android draws it; mirrors in RTL. */
    public val ArrowBack: ImageVector = icon("ArrowBack", autoMirror = true) {
        stroke {
            moveTo(19f, 12f)
            lineTo(5f, 12f)
            moveTo(11f, 6f)
            lineTo(5f, 12f)
            lineTo(11f, 18f)
        }
    }

    /** On to what comes next, as [ArrowBack] returns: the arrow between a range's two ends. Mirrors in RTL. */
    public val ArrowForward: ImageVector = icon("ArrowForward", autoMirror = true) {
        stroke {
            moveTo(5f, 12f)
            lineTo(19f, 12f)
            moveTo(13f, 6f)
            lineTo(19f, 12f)
            lineTo(13f, 18f)
        }
    }

    /** A page of a calendar: a date picker's field. Never mirrors. */
    public val Calendar: ImageVector = icon("Calendar") {
        stroke {
            moveTo(4f, 5f)
            lineTo(20f, 5f)
            lineTo(20f, 20f)
            lineTo(4f, 20f)
            close()
        }
        stroke {
            moveTo(4f, 10f)
            lineTo(20f, 10f)
            moveTo(8f, 3f)
            lineTo(8f, 7f)
            moveTo(16f, 3f)
            lineTo(16f, 7f)
        }
    }

    /**
     * A clock's face, its hands at the hour and a little past it: a time picker's field. A clock turns the same way in
     * every language, so it never mirrors.
     */
    public val Clock: ImageVector = icon("Clock") {
        ring(12f, 12f, CIRCLE_RADIUS)
        stroke {
            moveTo(12f, 7f)
            lineTo(12f, 12f)
            lineTo(15f, 14f)
        }
    }

    /**
     * Doing it again: a three-quarter turn, clockwise from the right and around to its head at the top right. A turn to
     * the right reads the same in every language, so it never mirrors.
     */
    public val Refresh: ImageVector = icon("Refresh") {
        stroke {
            moveTo(20f, 12f)
            lineTo(19.39f, 15.06f)
            lineTo(17.66f, 17.66f)
            lineTo(15.06f, 19.39f)
            lineTo(12f, 20f)
            lineTo(8.94f, 19.39f)
            lineTo(6.34f, 17.66f)
            lineTo(4.61f, 15.06f)
            lineTo(4f, 12f)
            lineTo(4.61f, 8.94f)
            lineTo(6.34f, 6.34f)
            lineTo(8.94f, 4.61f)
            lineTo(12f, 4f)
            lineTo(15.06f, 4.61f)
            lineTo(17.66f, 6.34f)
            lineTo(20f, 8.44f)
            moveTo(20f, 4f)
            lineTo(20f, 8.44f)
            lineTo(15.56f, 8.44f)
        }
    }

    /**
     * Showing more: a lens with a minus in it, which widens a range. A lens is held the same way in every language, so
     * it never mirrors.
     */
    public val ZoomOut: ImageVector = lens("ZoomOut", plus = false)

    /** Showing less: [ZoomOut]'s lens with a plus, which narrows the range. Never mirrors. */
    public val ZoomIn: ImageVector = lens("ZoomIn", plus = true)

    /**
     * Showing all of something at once, as large as it fits: four corners round a frame, as a view that fits what it
     * holds closes in on it. Never mirrors.
     */
    public val FitScreen: ImageVector = icon("FitScreen") {
        stroke {
            // The four corners, each out to the edge of the grid's room and back along the other side.
            moveTo(4f, 9f)
            lineTo(4f, 4f)
            lineTo(9f, 4f)
            moveTo(15f, 4f)
            lineTo(20f, 4f)
            lineTo(20f, 9f)
            moveTo(20f, 15f)
            lineTo(20f, 20f)
            lineTo(15f, 20f)
            moveTo(9f, 20f)
            lineTo(4f, 20f)
            lineTo(4f, 15f)
            // The frame they close in on.
            moveTo(9f, 9f)
            lineTo(15f, 9f)
            lineTo(15f, 15f)
            lineTo(9f, 15f)
            lineTo(9f, 9f)
        }
    }

    /** Something folded away: the pages a breadcrumb trail or a pagination leaves out. Never mirrors. */
    public val MoreHorizontal: ImageVector = icon("MoreHorizontal") {
        dot(6f, 12f, MORE_DOT_RADIUS)
        dot(12f, 12f, MORE_DOT_RADIUS)
        dot(18f, 12f, MORE_DOT_RADIUS)
    }

    /** Indeterminate or partly selected. */
    public val Minus: ImageVector = icon("Minus") {
        stroke {
            moveTo(6f, 12f)
            lineTo(18f, 12f)
        }
    }

    /** The menu a drawer opens: three lines, the mark it is known by. */
    public val Menu: ImageVector = icon("Menu") {
        stroke {
            moveTo(4f, 7f)
            lineTo(20f, 7f)
            moveTo(4f, 12f)
            lineTo(20f, 12f)
            moveTo(4f, 17f)
            lineTo(20f, 17f)
        }
    }

    /** Add. [Minus]'s line with the upright it is missing. */
    public val Plus: ImageVector = icon("Plus") {
        stroke {
            moveTo(6f, 12f)
            lineTo(18f, 12f)
            moveTo(12f, 6f)
            lineTo(12f, 18f)
        }
    }

    /** Information: an "i" in a circle, its dot at the top, the mark [Error] turns upside down. */
    public val Info: ImageVector = icon("Info") {
        ring(12f, 12f, CIRCLE_RADIUS)
        stroke {
            moveTo(12f, 11f)
            lineTo(12f, 16f)
        }
        dot(12f, 7.75f, DOT_RADIUS)
    }

    /** Success: a tick in a circle. */
    public val Success: ImageVector = icon("Success") {
        ring(12f, 12f, CIRCLE_RADIUS)
        stroke {
            moveTo(8f, 12.5f)
            lineTo(11f, 15.5f)
            lineTo(16f, 9.5f)
        }
    }

    /** Warning: an exclamation mark in a triangle, the one status icon with a different outline. */
    public val Warning: ImageVector = icon("Warning") {
        stroke {
            moveTo(12f, 3.5f)
            lineTo(21.5f, 20f)
            lineTo(2.5f, 20f)
            close()
        }
        stroke {
            moveTo(12f, 9.5f)
            lineTo(12f, 14f)
        }
        dot(12f, 17f, DOT_RADIUS)
    }

    /** Error: an exclamation mark in a circle, its dot at the bottom. */
    public val Error: ImageVector = icon("Error") {
        ring(12f, 12f, CIRCLE_RADIUS)
        stroke {
            moveTo(12f, 7.5f)
            lineTo(12f, 12.75f)
        }
        dot(12f, 16.25f, DOT_RADIUS)
    }

    /** A tray with a notch in its rim: an inbox. */
    public val Inbox: ImageVector = icon("Inbox") {
        stroke {
            moveTo(4f, 13f)
            lineTo(7f, 5f)
            lineTo(17f, 5f)
            lineTo(20f, 13f)
            lineTo(20f, 19f)
            lineTo(4f, 19f)
            close()
            moveTo(4f, 13f)
            lineTo(9f, 13f)
            lineTo(10f, 15.5f)
            lineTo(14f, 15.5f)
            lineTo(15f, 13f)
            lineTo(20f, 13f)
        }
    }

    /** A five-pointed star: something marked as a favourite. */
    public val Star: ImageVector = icon("Star") {
        stroke { star() }
    }

    /** A folder. */
    public val Folder: ImageVector = icon("Folder") {
        stroke { folder() }
    }

    /** A head and shoulders: a person, an account. */
    public val Person: ImageVector = icon("Person") {
        ring(12f, 8f, HEAD_RADIUS)
        curve { shoulders() }
    }

    /** A lens and its handle: a search. A lens is held the same way in every language, so it never mirrors. */
    public val Search: ImageVector = icon("Search") {
        ring(LENS_CENTRE, LENS_CENTRE, LENS_RADIUS)
        stroke {
            moveTo(15.5f, 15.5f)
            lineTo(20f, 20f)
        }
    }

    /** An arrow down onto a line: taking something out of the app as a file. Never mirrors. */
    public val Download: ImageVector = icon("Download") {
        stroke {
            moveTo(12f, 4f)
            lineTo(12f, 15f)
            moveTo(7f, 10f)
            lineTo(12f, 15f)
            lineTo(17f, 10f)
            moveTo(5f, 20f)
            lineTo(19f, 20f)
        }
    }

    /** An arrow up from a line: taking a file into the app. Never mirrors. */
    public val Upload: ImageVector = icon("Upload") {
        stroke {
            moveTo(12f, 15f)
            lineTo(12f, 4f)
            moveTo(7f, 9f)
            lineTo(12f, 4f)
            lineTo(17f, 9f)
            moveTo(5f, 20f)
            lineTo(19f, 20f)
        }
    }

    /**
     * A sheet with its upper corner folded: a file. The fold is at the upper right in every language, as a page's is
     * in a file manager, so it never mirrors.
     */
    public val File: ImageVector = icon("File") {
        stroke {
            moveTo(6f, 3f)
            lineTo(14f, 3f)
            lineTo(19f, 8f)
            lineTo(19f, 21f)
            lineTo(6f, 21f)
            close()
            moveTo(14f, 3f)
            lineTo(14f, 8f)
            lineTo(19f, 8f)
        }
    }

    /**
     * Two sheets, one behind the other: copying, of a code block or of a link. The sheet behind shows at the upper
     * left in every language, so it never mirrors.
     */
    public val Copy: ImageVector = icon("Copy") {
        // The sheet in front. Its corners are arcs its edges run into, so it has no corner for a join to draw.
        curve {
            moveTo(COPY_FRONT + COPY_CORNER, COPY_FRONT)
            lineTo(COPY_END - COPY_CORNER, COPY_FRONT)
            arcToRelative(COPY_CORNER, COPY_CORNER, 0f, false, true, COPY_CORNER, COPY_CORNER)
            lineTo(COPY_END, COPY_END - COPY_CORNER)
            arcToRelative(COPY_CORNER, COPY_CORNER, 0f, false, true, -COPY_CORNER, COPY_CORNER)
            lineTo(COPY_FRONT + COPY_CORNER, COPY_END)
            arcToRelative(COPY_CORNER, COPY_CORNER, 0f, false, true, -COPY_CORNER, -COPY_CORNER)
            lineTo(COPY_FRONT, COPY_FRONT + COPY_CORNER)
            arcToRelative(COPY_CORNER, COPY_CORNER, 0f, false, true, COPY_CORNER, -COPY_CORNER)
            close()
        }
        // What shows of the sheet behind it: its top edge, its corner and its start edge.
        curve {
            moveTo(COPY_BACK_END, COPY_BACK)
            lineTo(COPY_BACK - 1f + COPY_CORNER, COPY_BACK)
            arcToRelative(COPY_CORNER, COPY_CORNER, 0f, false, false, -COPY_CORNER, COPY_CORNER)
            lineTo(COPY_BACK - 1f, COPY_BACK_END)
        }
    }

    /** An eye: showing what is hidden, the text of a secure text field. It is the same eye in every language. */
    public val Eye: ImageVector = icon("Eye") {
        eye()
    }

    /**
     * [Eye] with a line through it: hiding the text again. The eye stops short of the line on either side, so that
     * the line is read as one drawn across the eye and not as part of it.
     */
    public val EyeOff: ImageVector = icon("EyeOff") {
        group(clipPathData = besideTheSlash) { eye() }
        stroke {
            moveTo(SLASH_START, SLASH_START)
            lineTo(SLASH_END, SLASH_END)
        }
    }

    /** Two upright bars: stopping what moves by itself for a while. */
    public val Pause: ImageVector = icon("Pause") {
        stroke {
            moveTo(9f, 6f)
            lineTo(9f, 18f)
            moveTo(15f, 6f)
            lineTo(15f, 18f)
        }
    }

    /**
     * A triangle that points to the right: letting what was stopped move again. A player's button points the same
     * way in every language, so it never mirrors.
     */
    public val Play: ImageVector = icon("Play") {
        stroke {
            moveTo(8f, 5.5f)
            lineTo(18.5f, 12f)
            lineTo(8f, 18.5f)
            close()
        }
    }

    /**
     * A picture in a frame, a sun over a hill: an image, or a value that is one, as a picture's address in a
     * document. It is the same picture in every language, so it never mirrors.
     */
    public val Image: ImageVector = icon("Image") {
        // The frame. Its corners are arcs its edges run into, as [Copy]'s sheets are.
        curve {
            moveTo(IMAGE_START + IMAGE_CORNER, IMAGE_START)
            lineTo(IMAGE_END - IMAGE_CORNER, IMAGE_START)
            arcToRelative(IMAGE_CORNER, IMAGE_CORNER, 0f, false, true, IMAGE_CORNER, IMAGE_CORNER)
            lineTo(IMAGE_END, IMAGE_END - IMAGE_CORNER)
            arcToRelative(IMAGE_CORNER, IMAGE_CORNER, 0f, false, true, -IMAGE_CORNER, IMAGE_CORNER)
            lineTo(IMAGE_START + IMAGE_CORNER, IMAGE_END)
            arcToRelative(IMAGE_CORNER, IMAGE_CORNER, 0f, false, true, -IMAGE_CORNER, -IMAGE_CORNER)
            lineTo(IMAGE_START, IMAGE_START + IMAGE_CORNER)
            arcToRelative(IMAGE_CORNER, IMAGE_CORNER, 0f, false, true, IMAGE_CORNER, -IMAGE_CORNER)
            close()
        }
        ring(9f, 9f, SUN_RADIUS)
        // The hill, from the frame's end edge down to its foot.
        stroke {
            moveTo(21f, 15f)
            lineTo(16f, 10f)
            lineTo(5f, 21f)
        }
    }

    /**
     * An arrow out of the upper corner of a box: a link that opens outside the app, in a browser or another app. It
     * points to the upper right in every language, as a link's mark does on a page, so it never mirrors.
     */
    public val ExternalLink: ImageVector = icon("ExternalLink") {
        stroke {
            // The box, open where the arrow leaves it.
            moveTo(18f, 14f)
            lineTo(18f, 20f)
            lineTo(4f, 20f)
            lineTo(4f, 6f)
            lineTo(10f, 6f)
            // The arrow: its head, and its shaft from the head into the box.
            moveTo(14f, 3f)
            lineTo(21f, 3f)
            lineTo(21f, 10f)
            moveTo(21f, 3f)
            lineTo(11f, 13f)
        }
    }

    /** The previous of a list read from the top: a search's previous match, a list scrolled up. Never mirrors. */
    public val ChevronUp: ImageVector = icon("ChevronUp") {
        stroke {
            moveTo(6f, 14.5f)
            lineTo(12f, 8.5f)
            lineTo(18f, 14.5f)
        }
    }

    /** What is written in a language: code, a format, a type. Code reads from the left everywhere: it never mirrors. */
    public val Code: ImageVector = icon("Code") {
        stroke {
            moveTo(8f, 7f)
            lineTo(3.5f, 12f)
            lineTo(8f, 17f)
            moveTo(16f, 7f)
            lineTo(20.5f, 12f)
            lineTo(16f, 17f)
            moveTo(13.5f, 5f)
            lineTo(10.5f, 19f)
        }
    }

    /** An app's settings: a wheel with eight teeth round a hole. */
    public val Settings: ImageVector = icon("Settings") {
        stroke { gear() }
        ring(12f, 12f, GEAR_HOLE)
    }

    /** A light appearance: a sun with eight rays. */
    public val Sun: ImageVector = icon("Sun") {
        ring(12f, 12f, SUN_DISC)
        stroke { rays() }
    }

    /** A dark appearance: a crescent. */
    public val Moon: ImageVector = icon("Moon") {
        // The edge of a disc and the edge of the disc that hides it, each a line of its own, so that the crescent's two
        // points are their round ends: see asSegments for why a join is not relied on.
        curve {
            moveTo(MOON_TOP_X, MOON_TOP_Y)
            arcToRelative(MOON_RADIUS, MOON_RADIUS, 0f, true, false, MOON_SPAN, MOON_SPAN)
        }
        curve {
            moveTo(MOON_TOP_X + MOON_SPAN, MOON_TOP_Y + MOON_SPAN)
            arcToRelative(MOON_SHADOW, MOON_SHADOW, 0f, false, true, -MOON_SPAN, -MOON_SPAN)
        }
    }

    /** A paste from the clipboard: a board, and the clip at its top. */
    public val Clipboard: ImageVector = icon("Clipboard") {
        // The board, open at its top where the clip stands. Its corners are arcs its edges run into.
        curve {
            moveTo(16f, 4f)
            lineTo(17f, 4f)
            arcToRelative(CORNER, CORNER, 0f, false, true, CORNER, CORNER)
            lineTo(19f, 19f)
            arcToRelative(CORNER, CORNER, 0f, false, true, -CORNER, CORNER)
            lineTo(7f, 21f)
            arcToRelative(CORNER, CORNER, 0f, false, true, -CORNER, -CORNER)
            lineTo(5f, 6f)
            arcToRelative(CORNER, CORNER, 0f, false, true, CORNER, -CORNER)
            lineTo(8f, 4f)
        }
        curve {
            moveTo(9f, 2f)
            lineTo(15f, 2f)
            arcToRelative(1f, 1f, 0f, false, true, 1f, 1f)
            lineTo(16f, 5f)
            arcToRelative(1f, 1f, 0f, false, true, -1f, 1f)
            lineTo(9f, 6f)
            arcToRelative(1f, 1f, 0f, false, true, -1f, -1f)
            lineTo(8f, 3f)
            arcToRelative(1f, 1f, 0f, false, true, 1f, -1f)
            close()
        }
    }

    /**
     * What was opened or done before: a clock's hands in a face whose edge turns back, against the clock, to an arrow's
     * head at its upper left. It never mirrors: a clock turns one way in every language.
     */
    public val History: ImageVector = icon("History") {
        curve {
            moveTo(4f, 12f)
            arcToRelative(HISTORY_RADIUS, HISTORY_RADIUS, 0f, true, false, 2.34f, -5.66f)
        }
        stroke {
            moveTo(6.34f, 2.34f)
            lineTo(6.34f, 6.34f)
            lineTo(10.34f, 6.34f)
            moveTo(12f, 8f)
            lineTo(12f, 12f)
            lineTo(15f, 14f)
        }
    }

    /** Throwing away: a bin, its lid and its handle. */
    public val Delete: ImageVector = icon("Delete") {
        stroke {
            moveTo(4f, 6.5f)
            lineTo(20f, 6.5f)
            moveTo(10f, 10.5f)
            lineTo(10f, 17f)
            moveTo(14f, 10.5f)
            lineTo(14f, 17f)
        }
        curve {
            moveTo(6f, 6.5f)
            lineTo(6f, 19f)
            arcToRelative(CORNER, CORNER, 0f, false, false, CORNER, CORNER)
            lineTo(16f, 21f)
            arcToRelative(CORNER, CORNER, 0f, false, false, CORNER, -CORNER)
            lineTo(18f, 6.5f)
        }
        curve {
            moveTo(9f, 6.5f)
            lineTo(9f, 4.5f)
            arcToRelative(HANDLE_CORNER, HANDLE_CORNER, 0f, false, true, HANDLE_CORNER, -HANDLE_CORNER)
            lineTo(13.5f, 3f)
            arcToRelative(HANDLE_CORNER, HANDLE_CORNER, 0f, false, true, HANDLE_CORNER, HANDLE_CORNER)
            lineTo(15f, 6.5f)
        }
    }

    /** Sending to another app or person: three points, the first joined to the other two. Never mirrors. */
    public val Share: ImageVector = icon("Share") {
        ring(18f, 5.5f, SHARE_POINT)
        ring(6f, 12f, SHARE_POINT)
        ring(18f, 18.5f, SHARE_POINT)
        stroke {
            moveTo(8.2f, 10.81f)
            lineTo(15.8f, 6.69f)
            moveTo(8.2f, 13.19f)
            lineTo(15.8f, 17.31f)
        }
    }

    /** A house: where an app starts. */
    public val Home: ImageVector = icon("Home") {
        stroke {
            roof()
            moveTo(6f, 9.5f)
            lineTo(6f, 20f)
            lineTo(18f, 20f)
            lineTo(18f, 9.5f)
            moveTo(10f, 20f)
            lineTo(10f, 14f)
            lineTo(14f, 14f)
            lineTo(14f, 20f)
        }
    }

    /** [Home] filled, its door left open: the destination an app is at. */
    public val HomeFilled: ImageVector = icon("HomeFilled") {
        stroke { roof() }
        solid {
            moveTo(6f, 9.5f)
            lineTo(12f, 4.25f)
            lineTo(18f, 9.5f)
            lineTo(18f, 20f)
            lineTo(15f, 20f)
            lineTo(15f, 14f)
            lineTo(9f, 14f)
            lineTo(9f, 20f)
            lineTo(6f, 20f)
            close()
        }
    }

    /** A bell: what the app has to tell, its notifications. */
    public val Bell: ImageVector = icon("Bell") {
        curve { bell() }
        bellsLines()
    }

    /** [Bell] filled: the destination an app is at. */
    public val BellFilled: ImageVector = icon("BellFilled") {
        solid {
            bell()
            close()
        }
        bellsLines()
    }

    /** Four squares: everything there is, side by side. */
    public val Grid: ImageVector = icon("Grid") {
        curve { squares() }
    }

    /** [Grid] filled: the destination an app is at. */
    public val GridFilled: ImageVector = icon("GridFilled") {
        solid { squares() }
    }

    /** [Inbox] with its tray filled: the destination an app is at. */
    public val InboxFilled: ImageVector = icon("InboxFilled") {
        stroke {
            moveTo(4f, 13f)
            lineTo(7f, 5f)
            lineTo(17f, 5f)
            lineTo(20f, 13f)
        }
        solid {
            moveTo(4f, 13f)
            lineTo(9f, 13f)
            lineTo(10f, 15.5f)
            lineTo(14f, 15.5f)
            lineTo(15f, 13f)
            lineTo(20f, 13f)
            lineTo(20f, 19f)
            lineTo(4f, 19f)
            close()
        }
    }

    /** [Star] filled: what is marked already, or the destination an app is at. */
    public val StarFilled: ImageVector = icon("StarFilled") {
        solid { star() }
    }

    /** [Folder] filled: the destination an app is at. */
    public val FolderFilled: ImageVector = icon("FolderFilled") {
        solid { folder() }
    }

    /** [Person] filled: the destination an app is at. */
    public val PersonFilled: ImageVector = icon("PersonFilled") {
        solid { circle(12f, 8f, HEAD_RADIUS) }
        solid {
            shoulders()
            close()
        }
    }

    /** [Calendar] with its days filled: the destination an app is at. */
    public val CalendarFilled: ImageVector = icon("CalendarFilled") {
        stroke {
            moveTo(4f, 10f)
            lineTo(4f, 5f)
            lineTo(20f, 5f)
            lineTo(20f, 10f)
            moveTo(8f, 3f)
            lineTo(8f, 7f)
            moveTo(16f, 3f)
            lineTo(16f, 7f)
        }
        solid {
            moveTo(4f, 10f)
            lineTo(20f, 10f)
            lineTo(20f, 20f)
            lineTo(4f, 20f)
            close()
        }
    }

    /** [Settings] filled, its hole left open: the destination an app is at. */
    public val SettingsFilled: ImageVector = icon("SettingsFilled") {
        solid {
            gear()
            circle(12f, 12f, GEAR_HOLE)
        }
    }

    /**
     * Every icon of this set, in the order it is documented: for a gallery, a picker or a test. An app that asks for it
     * has all of them in its bundle, whichever it draws.
     */
    public val all: List<ImageVector>
        get() = listOf(
            Check,
            Close,
            ChevronDown,
            ChevronForward,
            ChevronBack,
            FirstPage,
            LastPage,
            ArrowBack,
            ArrowForward,
            Calendar,
            Clock,
            Refresh,
            ZoomOut,
            ZoomIn,
            FitScreen,
            MoreHorizontal,
            Minus,
            Menu,
            Plus,
            Info,
            Success,
            Warning,
            Error,
            Inbox,
            Star,
            Folder,
            Person,
            Search,
            Download,
            Upload,
            File,
            Copy,
            Eye,
            EyeOff,
            Pause,
            Play,
            Image,
            ExternalLink,
            ChevronUp,
            Code,
            Settings,
            Sun,
            Moon,
            Clipboard,
            History,
            Delete,
            Share,
            Home,
            HomeFilled,
            Bell,
            BellFilled,
            Grid,
            GridFilled,
            InboxFilled,
            StarFilled,
            FolderFilled,
            PersonFilled,
            CalendarFilled,
            SettingsFilled
        )

    private const val GRID = 24f
    private const val FULL_TURN = 360f
    private const val HALF_TURN = 180f
    private const val QUARTER_TURN = 90f
    private const val RAYS = 8
    private const val STROKE = 2f
    private const val CIRCLE_RADIUS = 9f
    private const val DOT_RADIUS = 1.25f

    /** The three dots of [MoreHorizontal]: as wide as the stroke of the others, so they read at the same weight. */
    private const val MORE_DOT_RADIUS = 1.5f
    private const val LENS_CENTRE = 10.5f
    private const val LENS_RADIUS = 6.5f
    private const val HEAD_RADIUS = 3.5f
    private const val PUPIL_RADIUS = 3f

    /** [Copy]'s two sheets: where the one in front starts and ends, how round its corners are, and the one behind. */
    private const val COPY_FRONT = 9f
    private const val COPY_END = 20f
    private const val COPY_CORNER = 2.5f
    private const val COPY_BACK = 5f
    private const val COPY_BACK_END = 15f

    /** [Image]'s frame: where it starts and ends, both ways, and how round its corners are; and its sun. */
    private const val IMAGE_START = 3f
    private const val IMAGE_END = 21f
    private const val IMAGE_CORNER = 2f
    private const val SUN_RADIUS = 2f

    /** The round of a corner of [Clipboard]'s board and of [Delete]'s bin, and of [Delete]'s handle. */
    private const val CORNER = 2f
    private const val HANDLE_CORNER = 1.5f

    /**
     * [Settings]' wheel: its teeth, how far out they reach and where they rise from, how wide each is at its top and at
     * its foot either side of its middle, in degrees, and the hole in its middle.
     */
    private const val GEAR_TEETH = 8
    private const val GEAR_OUTER = 9.5f
    private const val GEAR_INNER = 7f
    private const val GEAR_TOP_HALF = 9f
    private const val GEAR_FOOT_HALF = 15f
    private const val GEAR_HOLE = 3f

    /** [Sun]'s disc, and where its rays start and end. */
    private const val SUN_DISC = 4f
    private const val RAY_START = 7f
    private const val RAY_END = 9.5f

    /**
     * [Moon]'s crescent: the upper of its two points, how far the lower one is to the right and down from it, the
     * disc's radius and the radius of the disc that hides it.
     */
    private const val MOON_TOP_X = 11.5f
    private const val MOON_TOP_Y = 3.5f
    private const val MOON_SPAN = 9f
    private const val MOON_RADIUS = 8.5f
    private const val MOON_SHADOW = 6.5f

    /** [History]'s face. */
    private const val HISTORY_RADIUS = 8f

    /** [Share]'s three points. */
    private const val SHARE_POINT = 2.5f

    /** [Bell]'s round and its clapper's. */
    private const val BELL_RADIUS = 6f
    private const val CLAPPER = 2f

    /**
     * [Grid]'s squares: where the first of a row and of a column starts and how far on the second is, how large each is
     * and how round its corners.
     */
    private const val SQUARE_START = 4f
    private const val SQUARE_STEP = 9.5f
    private const val SQUARE = 6.5f
    private const val SQUARE_CORNER = 1.5f

    /** The line through [EyeOff], from the upper left to the lower right. */
    private const val SLASH_START = 4f
    private const val SLASH_END = 20f

    /**
     * How far from a corner of the grid the band around that line reaches along an edge. The band is the line and a
     * gap of a unit and a quarter on either side of it, four and a half units across, and an edge crosses it at 45
     * degrees. A wider gap leaves too little of the pupil to be read at 18 pixels.
     */
    private const val SLASH_BAND = 3.2f

    /**
     * The grid without the band around [EyeOff]'s line: the corner above the line and the corner below it. It is
     * worked out when it is asked for and not kept: kept down here, it would not yet be set when the icon above reads
     * it.
     */
    private val besideTheSlash: List<PathNode>
        get() = PathBuilder().apply {
            moveTo(SLASH_BAND, 0f)
            lineTo(GRID, 0f)
            lineTo(GRID, GRID - SLASH_BAND)
            close()
            moveTo(0f, SLASH_BAND)
            lineTo(GRID - SLASH_BAND, GRID)
            lineTo(0f, GRID)
            close()
        }.nodes

    /**
     * An eye: its two lids and its pupil. Each lid is a line of its own, so that the corners where they meet are the
     * round ends of the two, as every corner here is ([asSegments]).
     */
    private fun ImageVector.Builder.eye() {
        curve {
            moveTo(2.5f, 12f)
            curveTo(5f, 7.5f, 8.5f, 5.5f, 12f, 5.5f)
            curveTo(15.5f, 5.5f, 19f, 7.5f, 21.5f, 12f)
        }
        curve {
            moveTo(2.5f, 12f)
            curveTo(5f, 16.5f, 8.5f, 18.5f, 12f, 18.5f)
            curveTo(15.5f, 18.5f, 19f, 16.5f, 21.5f, 12f)
        }
        ring(12f, 12f, PUPIL_RADIUS)
    }

    /**
     * [Settings]' wheel as one closed outline: each tooth rises from the foot of the wheel to its top and falls again,
     * the first straight up from the middle.
     */
    private fun PathBuilder.gear() {
        for (tooth in 0 until GEAR_TEETH) {
            val middle = tooth * FULL_TURN / GEAR_TEETH - QUARTER_TURN
            val corners = listOf(
                middle - GEAR_FOOT_HALF to GEAR_INNER,
                middle - GEAR_TOP_HALF to GEAR_OUTER,
                middle + GEAR_TOP_HALF to GEAR_OUTER,
                middle + GEAR_FOOT_HALF to GEAR_INNER
            )
            corners.forEachIndexed { index, (degrees, radius) ->
                val x = 12f + radius * cos(degrees.toRadians())
                val y = 12f + radius * sin(degrees.toRadians())
                if (tooth == 0 && index == 0) moveTo(x, y) else lineTo(x, y)
            }
        }
        close()
    }

    /** [Star]'s outline. */
    private fun PathBuilder.star() {
        moveTo(12f, 3.5f)
        lineTo(14.35f, 9.26f)
        lineTo(20.56f, 9.72f)
        lineTo(15.8f, 13.74f)
        lineTo(17.29f, 19.78f)
        lineTo(12f, 16.5f)
        lineTo(6.71f, 19.78f)
        lineTo(8.2f, 13.74f)
        lineTo(3.44f, 9.72f)
        lineTo(9.65f, 9.26f)
        close()
    }

    /** [Folder]'s outline. */
    private fun PathBuilder.folder() {
        moveTo(3.5f, 6f)
        lineTo(9.5f, 6f)
        lineTo(11.5f, 8.5f)
        lineTo(20.5f, 8.5f)
        lineTo(20.5f, 18.5f)
        lineTo(3.5f, 18.5f)
        close()
    }

    /** [Person]'s shoulders, open at their foot. */
    private fun PathBuilder.shoulders() {
        moveTo(5f, 20f)
        curveTo(5f, 15.5f, 8.5f, 13f, 12f, 13f)
        curveTo(15.5f, 13f, 19f, 15.5f, 19f, 20f)
    }

    /** [Home]'s roof, which reaches past its walls. */
    private fun PathBuilder.roof() {
        moveTo(4f, 11f)
        lineTo(12f, 4f)
        lineTo(20f, 11f)
    }

    /** [Bell]'s body, open at its foot. */
    private fun PathBuilder.bell() {
        moveTo(6f, 16.5f)
        lineTo(6f, 11f)
        arcToRelative(BELL_RADIUS, BELL_RADIUS, 0f, false, true, BELL_RADIUS * 2, 0f)
        lineTo(18f, 16.5f)
    }

    /** What [Bell] hangs from, the rim it stands on and the clapper under it. */
    private fun ImageVector.Builder.bellsLines() {
        stroke {
            moveTo(12f, 3f)
            lineTo(12f, 5f)
            moveTo(4f, 16.5f)
            lineTo(20f, 16.5f)
        }
        curve {
            moveTo(10f, 19.5f)
            arcToRelative(CLAPPER, CLAPPER, 0f, false, false, CLAPPER * 2, 0f)
        }
    }

    /** [Grid]'s four squares. */
    private fun PathBuilder.squares() {
        for (row in 0..1) {
            for (column in 0..1) roundedSquare(SQUARE_START + column * SQUARE_STEP, SQUARE_START + row * SQUARE_STEP)
        }
    }

    /** One of [Grid]'s squares: its corners are arcs its edges run into. */
    private fun PathBuilder.roundedSquare(
        left: Float,
        top: Float
    ) {
        val side = SQUARE - SQUARE_CORNER * 2
        moveTo(left + SQUARE_CORNER, top)
        horizontalLineToRelative(side)
        arcToRelative(SQUARE_CORNER, SQUARE_CORNER, 0f, false, true, SQUARE_CORNER, SQUARE_CORNER)
        verticalLineToRelative(side)
        arcToRelative(SQUARE_CORNER, SQUARE_CORNER, 0f, false, true, -SQUARE_CORNER, SQUARE_CORNER)
        horizontalLineToRelative(-side)
        arcToRelative(SQUARE_CORNER, SQUARE_CORNER, 0f, false, true, -SQUARE_CORNER, -SQUARE_CORNER)
        verticalLineToRelative(-side)
        arcToRelative(SQUARE_CORNER, SQUARE_CORNER, 0f, false, true, SQUARE_CORNER, -SQUARE_CORNER)
        close()
    }

    /** [Sun]'s eight rays, every eighth of a turn from straight up. */
    private fun PathBuilder.rays() {
        for (ray in 0 until RAYS) {
            val angle = (ray * FULL_TURN / RAYS).toRadians()
            moveTo(12f + RAY_START * cos(angle), 12f + RAY_START * sin(angle))
            lineTo(12f + RAY_END * cos(angle), 12f + RAY_END * sin(angle))
        }
    }

    private fun Float.toRadians(): Float = this * PI.toFloat() / HALF_TURN

    /** The zoom icons: a lens, its handle out to the lower right from the rim at 45 degrees, and a minus or a plus. */
    private fun lens(
        name: String,
        plus: Boolean
    ): ImageVector = icon(name) {
        ring(LENS_CENTRE, LENS_CENTRE, LENS_RADIUS)
        stroke {
            moveTo(15.1f, 15.1f)
            lineTo(20f, 20f)
            moveTo(7.5f, 10.5f)
            lineTo(13.5f, 10.5f)
            if (plus) {
                moveTo(10.5f, 7.5f)
                lineTo(10.5f, 13.5f)
            }
        }
    }

    private fun icon(
        name: String,
        autoMirror: Boolean = false,
        content: ImageVector.Builder.() -> Unit
    ): ImageVector = ImageVector.Builder(
        name = name,
        defaultWidth = GRID.dp,
        defaultHeight = GRID.dp,
        viewportWidth = GRID,
        viewportHeight = GRID,
        autoMirror = autoMirror
    ).apply(content).build()

    /**
     * Lines in the stroke every icon here is drawn with: two units wide, round at their ends and corners. Each line is
     * drawn on its own, so the corners are its round caps: see [asSegments].
     */
    private fun ImageVector.Builder.stroke(lines: PathBuilder.() -> Unit) {
        stroked(PathBuilder().apply(lines).nodes.asSegments())
    }

    /** A smooth line in the same stroke, a curve or a circle. It has no corners, so it is drawn as it is. */
    private fun ImageVector.Builder.curve(line: PathBuilder.() -> Unit) {
        stroked(PathBuilder().apply(line).nodes)
    }

    /** A circle's outline, in the same stroke. */
    private fun ImageVector.Builder.ring(
        centreX: Float,
        centreY: Float,
        radius: Float
    ) {
        curve { circle(centreX, centreY, radius) }
    }

    /**
     * A shape filled, with the stroke of the others round it, so that it is as large as its outlined icon. What a
     * second outline inside it encloses is left open.
     */
    private fun ImageVector.Builder.solid(outline: PathBuilder.() -> Unit) {
        addPath(
            pathData = PathBuilder().apply(outline).nodes,
            pathFillType = PathFillType.EvenOdd,
            fill = SolidColor(Color.Black),
            stroke = SolidColor(Color.Black),
            strokeLineWidth = STROKE,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        )
    }

    private fun ImageVector.Builder.stroked(nodes: List<PathNode>) {
        addPath(
            pathData = nodes,
            stroke = SolidColor(Color.Black),
            strokeLineWidth = STROKE,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        )
    }

    /**
     * The same lines, each one a contour of its own, so that where two meet their round caps cover exactly what a round
     * join would. A corner is then the caps of the lines that meet at it, drawn alike by every renderer of vectors, and
     * the icons are drawn here as Pantrix's own screenshots record them.
     */
    private fun List<PathNode>.asSegments(): List<PathNode> {
        val segments = mutableListOf<PathNode>()
        var start = Offset.Zero
        var current = Offset.Zero
        for (node in this) {
            if (node is PathNode.MoveTo) {
                start = Offset(node.x, node.y)
                current = start
                continue
            }
            val next = when (node) {
                is PathNode.LineTo -> Offset(node.x, node.y)
                PathNode.Close -> start
                else -> error("Only straight lines are drawn a line at a time: $node")
            }
            segments += PathNode.MoveTo(current.x, current.y)
            segments += PathNode.LineTo(next.x, next.y)
            current = next
        }
        return segments
    }

    /** A filled circle: the dot of an "i" or of an exclamation mark. */
    private fun ImageVector.Builder.dot(
        centreX: Float,
        centreY: Float,
        radius: Float
    ) {
        path(fill = SolidColor(Color.Black)) { circle(centreX, centreY, radius) }
    }

    /** A circle as two half turns, the way an SVG path draws one. */
    private fun PathBuilder.circle(
        centreX: Float,
        centreY: Float,
        radius: Float
    ) {
        moveTo(centreX - radius, centreY)
        arcToRelative(radius, radius, 0f, isMoreThanHalf = false, isPositiveArc = true, dx1 = radius * 2, dy1 = 0f)
        arcToRelative(radius, radius, 0f, isMoreThanHalf = false, isPositiveArc = true, dx1 = -radius * 2, dy1 = 0f)
        close()
    }
}
