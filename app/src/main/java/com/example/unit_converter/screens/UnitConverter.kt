package com.example.unit_converter.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

@Composable
fun UnitConverterScreen(modifier: Modifier = Modifier) {

    var inputValue = remember { mutableStateOf("") }
    var outPutValue = remember { mutableStateOf("") }

    var inputUnit = remember { mutableStateOf("Meters") }
    var outPutUnit = remember { mutableStateOf("Meters") }
    // Use rememberSaveable for dropdown expanded states
    var isInputExpanded = rememberSaveable { mutableStateOf(false) }
    var isOutputExpanded = rememberSaveable { mutableStateOf(false) }
    var inPutCnversionFactor = remember { mutableStateOf(1.0) }
    var outPutConversionFactor = remember { mutableStateOf(1.0) }

    fun convertUnits(value: String, fromUnit: String, toUnit: String): String {
        // Conversion logic here
        // For simplicity, let's assume all units are in meters
        val inputValueInMeters = value.toDoubleOrNull() ?: 0.0
        val outputValue =
            ((inputValueInMeters * inPutCnversionFactor.value / outPutConversionFactor.value) * 100).roundToInt() / 100.0;
        return outputValue.toString()
    }


    Scaffold(
        modifier = Modifier.fillMaxSize(),

        )
    { innerPadding ->

        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Text(
                text = "Unit Converter",
                modifier = Modifier.padding(bottom = 16.dp)
            )
            Spacer(
                modifier = Modifier.height(32.dp)
            )
            OutlinedTextField(
                value = inputValue.value,
                onValueChange = { inputValue.value = it },
                label = { Text("Input Value") },
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {

                CustomDropDownButton(

                    selectedItem = inputUnit.value,
                    onItemSelected = { selectedItem, conversionFactor ->
                        inputUnit.value = selectedItem
                        inPutCnversionFactor.value = conversionFactor
                        inputValue.value = convertUnits(
                            inputValue.value,
                            inputUnit.value,
                            outPutUnit.value
                        )

                        // Handle conversion factor if needed
                    },
                    modifier = Modifier.weight(1f),
                    expanded = isInputExpanded.value,
                    label = "Input Unit",
                    onExpandedChange = { value ->
                        isInputExpanded.value = value
                        if (value) {
                            // HIGHLIGHT: Close output dropdown when input dropdown is opened
                            isOutputExpanded.value = false
                        }
                    }
                )

                Spacer(modifier = Modifier.width(16.dp))

                CustomDropDownButton(

                    selectedItem = outPutUnit.value,
                    onItemSelected = { selectedItem, conversionFactor ->
                        outPutUnit.value = selectedItem;
                        outPutConversionFactor.value = conversionFactor;
                        outPutValue.value = convertUnits(
                            inputValue.value,
                            inputUnit.value,
                            outPutUnit.value
                        )
                        // Handle conversion factor if needed
                    },
                    modifier = Modifier.weight(1f),
                    expanded = isOutputExpanded.value,
                    label = "Output Unit",
                    onExpandedChange = { value ->
                        println("Selected Output Unit: ${value}");
                        isOutputExpanded.value = value
                        if (value) {
                            // HIGHLIGHT: Close input dropdown when output dropdown is opened
                            isInputExpanded.value = false
                        }
                    }
                )

            }

            Text(
                text = "Converted Value: ${outPutValue.value}",
                modifier = Modifier.padding(top = 16.dp)
            )
        }
    }


}

@Composable
fun CustomDropDownButton(
    modifier: Modifier,
    expanded: Boolean,
    label: String,
    onExpandedChange: (Boolean) -> Unit,
    selectedItem: String,
    onItemSelected: (String, Double) -> Unit,
) {
    println("initial expanded: $expanded")
    Box {
        Button(
            modifier = modifier.wrapContentSize(),
            onClick = {
                onExpandedChange(!expanded)
            }
        ) {

            Text(text = if (selectedItem.isNotEmpty()) selectedItem else label)
            Icon(
                imageVector = Icons.Default.ArrowDropDown,
                contentDescription = "Dropdown Icon",
                modifier = Modifier.rotate(
                    if (expanded) 180f else 0f
                )
            )

        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { onExpandedChange(false) },
            modifier = Modifier

        ) {
            listOf(
                "Centimeters" to 0.1,
                "Meters" to 1.0,
                "Feet" to 0.3048,
                "Inches" to 0.0254,
                "Millimeters" to 0.001,
            ).forEach { (unit, factor) ->
                DropdownMenuItem(

                    text = {
                        Text(
                            text = unit
                        )
                    },
                    onClick = {
                        onItemSelected(
                            unit,
                            factor
                        )
                        onExpandedChange(false)

                    }
                )
            }

        }
    }

}

@Preview(
    showSystemUi = true,
    showBackground = true
)
@Composable
fun ItsPreView(modifier: Modifier = Modifier) {
    UnitConverterScreen();
}