package practice.wk03

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

/**
 * Week 3 practice — build the screen in materials/wk03/mockup-brief.md
 *
 *  ┌────────────────────────────────────────────┐
 *  │  ( ◉ )  Weekly Planner              ♡      │  1. header
 *  │         14 tasks this week                 │
 *  │                                            │
 *  │   ┌────────┬────────┬────────┐             │  2. stats row
 *  │   │   8    │   4    │   2    │             │
 *  │   │  done  │ active │overdue │             │
 *  │   └────────┴────────┴────────┘             │
 *  │                                            │
 *  │  Today                                     │  3. heading
 *  │  ────────────────────────────────────────  │
 *  │  ●  Submit A1 draft            4 Dec        │  4. three items,
 *  │  ●  Read the rubric            2 Dec        │     same layout
 *  │  ●  Set up the emulator        1 Dec        │
 *  │                                            │
 *  │  [  Add task  ]   [  View all  ]           │  5. two buttons
 *  └────────────────────────────────────────────┘
 *
 * Do the TODOs in order. Preview after each one.
 */
@Composable
fun MockScreen(modifier: Modifier = Modifier, title: String = "Weekly Planner") {

    // TODO 6: the heart needs to remember whether it is filled.
    //         Declare that state here. (One line. We come back to it.)

    var isHeartFilled by rememberSaveable { mutableStateOf<Boolean>(false) }

    Column(
        modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        // ---- 1. Header -------------------------------------------------
        // A Row containing: a circle, then a Column of title + subtitle,
        // then the heart pushed to the far right.

        //
        // TODO 1a: make the Box below circular and give it a colour.
        //          Hint: Modifier.size(...).clip(CircleShape).background(...)
        // TODO 1b: put the title and subtitle in a Column beside it.
        //          Use MaterialTheme.typography — no hardcoded sp.
        // TODO 1c: push the heart to the right edge.
        //          Hint: Modifier.weight(1f) on the part that should stretch.
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(48.dp)
                    .clip(CircleShape)
                    .background(Color.Cyan)
            )                     // ← the avatar

            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1.0f)) {
                Text(title, style = MaterialTheme.typography.headlineMedium)
                Text("14 tasks this week", style = MaterialTheme.typography.titleSmall)
            }

            Text(if (isHeartFilled) "♥" else "♡", Modifier.clickable { isHeartFilled = true })
        }

        Spacer(Modifier.height(24.dp))

        // ---- 2. Stats row ----------------------------------------------
        // Three stats sharing the width evenly.
        //
        // TODO 2: give each Stat a Modifier.weight(1f) so they share the row.
        //         Try it without weight first, and look at what happens.
        Row(Modifier.fillMaxWidth()) {
            Stat(value = "8", label = "done", Modifier.weight(1.0f))
            Stat(value = "4", label = "active", Modifier.weight(1.0f))
            Stat(value = "2", label = "overdue", Modifier.weight(1.0f))
        }

        Spacer(Modifier.height(24.dp))

        // ---- 3. Section heading ----------------------------------------

        // TODO 3: a heading, then a divider under it.
        //         Hint: HorizontalDivider()

        Text("Today", style = MaterialTheme.typography.titleLarge)
        HorizontalDivider()

        // ---- 4. Three items --------------------------------------------
        // TODO 4: three TaskRow calls with different content.
        //         Write them out by hand. Yes, all three. You will find out
        //         in Week 4 why that stops being a good idea.

        TaskRow("Submit A1 draft", "4 Dec")
        TaskRow("Read the rubric", "2 Dec")
        TaskRow("Set up the emulator", "1 Dec")

        Spacer(Modifier.weight(1f))     // pushes the buttons to the bottom

        // ---- 5. Two buttons --------------------------------------------
        // TODO 5: two buttons side by side, sharing the width.
        
        Row {
            Button({}, modifier = Modifier.weight(1.0f)) {
                Text("Add task")
            }

            Button({}, modifier = Modifier.weight(1.0f)) {
                Text("View all")
            }
        }
    }
}

/** One statistic: a big number over a small label. */
@Composable
private fun Stat(value: String, label: String, modifier: Modifier = Modifier) {
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.headlineSmall)
        Text(label, style = MaterialTheme.typography.bodySmall)
    }
}

/** One row in the list: a dot, a title that flexes, and a date. */
@Composable
private fun TaskRow(title: String, date: String, modifier: Modifier = Modifier) {
    Row(modifier) {
        Text(title, Modifier.weight(1.0f))
        Text(date)
    }
}

// ---- 6. Previews ---------------------------------------------------------
// TODO: a second preview showing a DIFFERENT state — try the empty version,
//       or a very long title. Two previews of the same composable is normal.
@Preview(showBackground = true)
@Composable
private fun MockScreenPreviewEmpty() {
    MaterialTheme { MockScreen(title = "") }
}

@Preview(showBackground = true)
@Composable
private fun MockScreenPreviewLongTitle() {
    MaterialTheme { MockScreen(title = "AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA") }
}
