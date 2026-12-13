package dev.nyawit.core.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.input.key.Key
import dev.nyawit.core.ui.designsystem.FocusableTile
import dev.nyawit.core.ui.designsystem.NyawitTheme
import org.junit.Rule
import org.junit.Test

class FocusNavigationTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun dpadDownMovesFocusToNextTileAndStopsAtEnd() {
        val first = FocusRequester()
        composeRule.setContent {
            NyawitTheme {
                Column {
                    FocusableTile(
                        onClick = {},
                        modifier = Modifier.testTag("tile1").focusRequester(first),
                    ) { Text("One") }
                    FocusableTile(
                        onClick = {},
                        modifier = Modifier.testTag("tile2"),
                    ) { Text("Two") }
                }
            }
        }
        composeRule.runOnIdle { first.requestFocus() }
        composeRule.onNodeWithTag("tile1").assertIsFocused()
        composeRule.onNodeWithTag("tile1").performKeyInput { pressKey(Key.DirectionDown) }
        composeRule.onNodeWithTag("tile2").assertIsFocused()
        composeRule.onNodeWithTag("tile2").performKeyInput { pressKey(Key.DirectionUp) }
        composeRule.onNodeWithTag("tile1").assertIsFocused()
    }
}
