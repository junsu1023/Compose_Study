package com.example.composestudy

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.composestudy.ui.theme.ComposeStudyTheme
import kotlinx.coroutines.flow.collectLatest

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            ComposeStudyTheme {
                val radioOptions = listOf("Radio 1", "Radio 2")
                var selected by remember { mutableStateOf(0) }

                val onClick: (Int) -> Unit = { index ->
                    selected = index
                    Log.d("Click Event", "Click Radio $index")
                }

                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val listState = rememberLazyListState()

                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        state = listState
                    ) {
                        itemsIndexed(radioOptions) { index, text ->
                            RadioTextComponent(
                                onClick = { onClick(index) }
                            ) { isPressed ->
                                RadioAndText(
                                    text = text,
                                    selected = selected == index,
                                    isPressed = isPressed
                                )
                            }
                        }
                    }

//                    Column(
//                        modifier = Modifier.fillMaxSize()
//                    ) {
//                        radioOptions.forEachIndexed { index, text ->
//                            RadioTextComponent(
//                                onClick = { onClick(index) }
//                            ) { isPressed ->
//                                RadioAndText(
//                                    text = text,
//                                    selected = selected == index,
//                                    isPressed = isPressed
//                                )
//                            }
//                        }
//                    }
                }
            }
        }
    }
}

@Composable
fun RadioTextComponent(
    onClick: () -> Unit,
    content: @Composable (Boolean) -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
//    val isPressed by interactionSource.collectIsPressedAsState()
    var isPressed by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(100.dp)
            .clickable(
                onClick = onClick,
                indication = null,
                interactionSource = interactionSource
            )
            .nestedPointerInput { pressed -> isPressed = pressed },
        verticalAlignment = Alignment.CenterVertically
    ) {
        content(isPressed)
    }
}

@Composable
fun RadioAndText(
    text: String,
    selected: Boolean,
    isPressed: Boolean
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(50.dp)
            .padding(start = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = painterResource(R.drawable.check).takeIf { selected } ?: painterResource(R.drawable.uncheck),
            tint = if(isPressed) Color.Black.copy(0.5f) else Color.Black,
            contentDescription = null
        )

        Spacer(modifier = Modifier.width(10.dp))

        Text(
            text = text,
            color = if(isPressed) Color.Black.copy(0.5f) else Color.Black
        )
    }
}

fun Modifier.nestedPointerInput(
    enabled: Boolean = true,
    setPressedState: (Boolean) -> Unit
): Modifier = composed {
    var isPressed by remember { mutableStateOf(false) }

    this.pointerInput(enabled) {
        if (enabled) {
            awaitPointerEventScope {
                while (true) {
                    val event = awaitPointerEvent(PointerEventPass.Main)
                    val changes = event.changes

                    val pressedChange = changes.firstOrNull { it.pressed }
                    val releasedChange = changes.firstOrNull { !it.pressed && it.previousPressed }

                    when {
                        // Press
                        event.type == PointerEventType.Press && pressedChange != null -> {
                            isPressed = true
                            setPressedState(true)
                        }
                        // Release
                        event.type == PointerEventType.Release && releasedChange != null -> {
                            isPressed = false
                            setPressedState(false)
                        }
                        // Move(스크롤 판단)
                        event.type == PointerEventType.Move && isPressed -> {
                            val isInside = changes.all {
                                it.position.x >= 0 && it.position.x <= size.width &&
                                        it.position.y > size.height / 3 && it.position.y < (size.height - size.height / 3)
                            }

                            if (!isInside) {
                                isPressed = false
                                setPressedState(false)
                            }
                        }
                    }

                    // PointerEvent가 다른 곳에서 소비되었는지 확인
                    if (changes.any { it.isConsumed }) {
                        if (isPressed) {
                            isPressed = false
                            setPressedState(false)
                        }
                    }
                }
            }
        } else {
            if (isPressed) {
                isPressed = false
                setPressedState(false)
            }
        }
    }
}