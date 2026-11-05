package com.pantrixui.android.foundation.platform

import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import kotlin.test.Test
import kotlin.test.assertEquals

/** What a field of numbers asks its keyboard for: a keyboard of numbers and the action that was named. */
class NumberKeyboardTest {
    @Test
    fun a_number_s_keyboard_is_one_of_numbers_with_the_action_that_is_named() {
        listOf(ImeAction.Go, ImeAction.Next, ImeAction.Done, ImeAction.Search, ImeAction.Send).forEach { action ->
            val keyboard = numberKeyboardOptions(action)
            assertEquals(KeyboardType.Number to action, keyboard.keyboardType to keyboard.imeAction)
        }
    }

    @Test
    fun a_number_with_a_fraction_asks_for_the_decimal_keyboard() {
        val keyboard = numberKeyboardOptions(ImeAction.Done, decimal = true)
        assertEquals(KeyboardType.Decimal to ImeAction.Done, keyboard.keyboardType to keyboard.imeAction)
    }

    @Test
    fun a_number_with_no_action_named_has_the_keyboard_s_own() {
        val keyboard = numberKeyboardOptions()
        assertEquals(KeyboardType.Number to ImeAction.Default, keyboard.keyboardType to keyboard.imeAction)
        assertEquals(KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Default), keyboard)
    }
}
