package com.pantrixui.android.samples.analytics

import com.pantrixui.android.foundation.analytics.PantrixUiEvent
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.time.Instant

/**
 * What the plan makes of the screen's events: a planned one by its name with only the values it keeps, any other the
 * generic one with Pantrix's own values alone, and an app's key only where the plan says it is no personal data.
 */
@RunWith(RobolectricTestRunner::class)
class TrackingPlanTest {
    @Test
    fun a_planned_event_goes_by_the_plan_s_name_with_only_the_values_it_keeps() {
        val pay = PantrixUiEvent("Button", "click", "Checkout.Button_pay", CHECKOUT, mapOf("variant" to "Solid"))
        assertEquals(
            ProductEvent("checkout_pay_tapped", mapOf("variant" to "Solid"), AT),
            CHECKOUT_PLAN.productEventOf(pay, AT)
        )
        val more = PantrixUiEvent(
            "IconButton",
            "click",
            "Checkout.IconButton_more",
            CHECKOUT,
            mapOf("variant" to "Text")
        )
        assertEquals(ProductEvent("quantity_increased", emptyMap(), AT), CHECKOUT_PLAN.productEventOf(more, AT))
    }

    /** The shipping method goes with its event by its segment's key: the plan says it is no personal data. */
    @Test
    fun an_app_s_key_goes_only_where_the_plan_says_it_is_no_personal_data() {
        val chosen = PantrixUiEvent(
            "SegmentButton",
            "select",
            "Checkout.SegmentButton_shipping",
            CHECKOUT,
            mapOf("segment" to "express")
        )
        assertEquals(mapOf("segment" to "express"), CHECKOUT_PLAN.productEventOf(chosen, AT).properties)
        val row = PantrixUiEvent("DataTable", "open", "Orders.DataTable_people", "Orders", mapOf("row" to "ada"))
        assertEquals(
            mapOf(
                "ui_component" to "DataTable",
                "ui_action" to "open",
                "ui_screen" to "Orders",
                "ui_tag" to "Orders.DataTable_people"
            ),
            CHECKOUT_PLAN.productEventOf(row, AT).properties,
            "a table's row went out with no word of the plan's"
        )
    }

    @Test
    fun any_other_event_is_the_generic_one_with_pantrix_s_own_values_alone() {
        val toggle = PantrixUiEvent(
            "MultiSelect",
            "toggle",
            "Checkout.MultiSelect_extras",
            CHECKOUT,
            mapOf("option" to "gift_wrap", "selected" to "true")
        )
        assertEquals(
            ProductEvent(
                GENERIC_EVENT,
                mapOf(
                    "ui_component" to "MultiSelect",
                    "ui_action" to "toggle",
                    "ui_screen" to CHECKOUT,
                    "ui_tag" to "Checkout.MultiSelect_extras",
                    "selected" to "true"
                ),
                AT
            ),
            CHECKOUT_PLAN.productEventOf(toggle, AT)
        )
    }

    /** A tag of a call site changes with the code: it names no planned event, and the generic event leaves it out. */
    @Test
    fun the_tag_of_a_call_site_names_no_planned_event_and_is_left_out() {
        val unkeyed = PantrixUiEvent(
            "Button",
            "click",
            "Checkout.Button#1k3z9",
            CHECKOUT,
            mapOf("variant" to "Solid")
        )
        assertEquals(
            ProductEvent(
                GENERIC_EVENT,
                mapOf(
                    "ui_component" to "Button",
                    "ui_action" to "click",
                    "ui_screen" to CHECKOUT,
                    "variant" to "Solid"
                ),
                AT
            ),
            CHECKOUT_PLAN.productEventOf(unkeyed, AT)
        )
    }

    @Test
    fun a_plan_refuses_what_would_let_an_app_s_key_or_a_call_site_through() {
        assertFailsWith<IllegalArgumentException>("an app's key kept as Pantrix's own") {
            TrackingPlan(listOf(PlannedEvent("Orders.DataTable_people", "open", "row_opened", keep = setOf("row"))))
        }
        assertFailsWith<IllegalArgumentException>("the tag of a call site") {
            TrackingPlan(listOf(PlannedEvent("Checkout.Button#1k3z9", "click", "tapped")))
        }
        assertFailsWith<IllegalArgumentException>("two events told by one tag and action") {
            TrackingPlan(
                listOf(
                    PlannedEvent("Checkout.Button_pay", "click", "pay"),
                    PlannedEvent("Checkout.Button_pay", "click", "pay_again")
                )
            )
        }
    }
}

private val AT = Instant.parse("2026-10-24T09:00:00Z")
