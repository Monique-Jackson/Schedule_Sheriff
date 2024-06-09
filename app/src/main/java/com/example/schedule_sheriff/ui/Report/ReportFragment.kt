package com.example.schedule_sheriff.ui.Report

import android.app.DatePickerDialog
import android.content.ActivityNotFoundException
import android.content.Intent
import android.graphics.Paint
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color.Companion.Blue
import androidx.compose.ui.graphics.Color.Companion.Gray
import androidx.compose.ui.graphics.Color.Companion.Red
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.schedule_sheriff.FirebaseHelper
import com.example.schedule_sheriff.R
import java.io.File
import java.text.SimpleDateFormat
import java.time.LocalDate
import java.util.Calendar
import java.util.Date
import java.util.Locale


class ReportFragment : Fragment() {

    private lateinit var startDateButton: Button
    private lateinit var endDateButton: Button
    private lateinit var generateBtn: Button
    private lateinit var btnMonthlyReport:Button
     var totalHoursRetrieved = false
    var totalTrophiesRetrieved = false
    var minHoursRetrieved = false
    var maxHoursRetrieved = false
    private lateinit var totalHoursText : TextView

    private var startDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
    private var endDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val view = inflater.inflate(R.layout.fragment_report, container, false)
        startDateButton = view.findViewById(R.id.startDateButton)
        endDateButton = view.findViewById(R.id.endDateButton)
        generateBtn = view.findViewById(R.id.generateBtn)
        val composeView = view.findViewById<ComposeView>(R.id.compose_view)
        totalHoursText = view.findViewById(R.id.totalHoursTextView)
        val maxHoursLabel = view.findViewById<TextView>(R.id.maxHoursLabel)
        val minHoursLabel = view.findViewById<TextView>(R.id.minHoursLabel)
        btnMonthlyReport = view.findViewById(R.id.BtnMonthlyReport)
        setupBackButton(view)

        val currentDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        startDate = currentDate
        endDate = currentDate
        startDateButton.text = startDate
        endDateButton.text = endDate
        btnMonthlyReport.setOnClickListener{
            monthlyReport(composeView)
        }

        // Accessing exportBtn
        val exportButton = view.findViewById<Button>(R.id.exportBtn)
        exportButton.setOnClickListener {
            val userId = FirebaseHelper.getCurrentUser()

            // Check if user is logged in
            if (userId != null) {
                // Prepare CSV data
                val csvContent = StringBuilder()
                csvContent.append(" , , , , , , , , \n") // CSV header

                // Get categories with task data
                FirebaseHelper.getCategoriesWithData { categoryDataList ->
                    categoryDataList.forEach { categoryData ->
                        val categoryName = categoryData.categoryName
                        categoryData.tasks.forEach { task ->
                            val taskName = task.task_name
                            val taskDetails = task.task_description // Modify this according to your task data structure

                            // Append initial data
                            csvContent.append("$categoryName,$taskName,$taskDetails,")

                            val currentDate = FirebaseHelper.getCurrentDateString()

                            // Get worked hours for each task (asynchronously)
                            FirebaseHelper.getAllWorkedHours(userId) { workedHoursMap ->
                                val timeString = workedHoursMap[currentDate]
                                val hoursWorked = if (timeString != null) {
                                    val parts = timeString.split(":")
                                    val hours = parts[0].toDoubleOrNull() ?: 0.0
                                    val minutes = parts[1].toDoubleOrNull() ?: 0.0
                                    val seconds = parts[2].toDoubleOrNull() ?: 0.0
                                    hours + (minutes / 60) + (seconds / 3600)
                                } else {
                                    0.0
                                }

                                // Append hours worked only after retrieval
                                csvContent.append("$currentDate,$hoursWorked,")

                                // Get total hours (asynchronously)
                                FirebaseHelper.getTotalHours { totalHours ->
                                    csvContent.append("$totalHours,")
                                    totalHoursRetrieved = true
                                    checkAndAppendRemainingData(csvContent, userId, currentDate)
                                }

                                // Get trophies (asynchronously)
                                FirebaseHelper.getTotalTrophies { totalTrophies ->
                                    csvContent.append("$totalTrophies,")
                                    totalTrophiesRetrieved = true
                                    checkAndAppendRemainingData(csvContent, userId, currentDate)
                                }

                                // Get current minimum hours (asynchronously)
                                FirebaseHelper.getCurrentMinHours { minHours ->
                                    csvContent.append("$minHours,")
                                    minHoursRetrieved = true
                                    checkAndAppendRemainingData(csvContent, userId, currentDate)
                                }

                                // Get current maximum hours (asynchronously)
                                FirebaseHelper.getCurrentMaxHours { maxHours ->
                                    csvContent.append("$maxHours\n") // Append data and line break
                                    maxHoursRetrieved = true
                                    checkAndAppendRemainingData(csvContent, userId, currentDate)
                                }
                            }
                            csvContent.append("\n") // Add line break after each task's data
                        }
                    }
                }
            } else {
                // Handle case where no user is signed in
                Toast.makeText(context, "Error: No user signed in", Toast.LENGTH_SHORT).show()
            }
        }

        startDateButton.setOnClickListener {
            showDatePickerDialog(true)
        }
        endDateButton.setOnClickListener {
            showDatePickerDialog(false)
        }

        generateBtn.setOnClickListener {
            generateReport(composeView, startDate, endDate)
        }

        FirebaseHelper.getMinHours { minHours ->
            minHoursLabel.text = "Min Hours: $minHours"
        }

        FirebaseHelper.getMaxHours { maxHours ->
            maxHoursLabel.text = "Max Hours: $maxHours"
        }

        FirebaseHelper.getTotalHoursString { totalHours ->
            totalHoursText.text = "Total Hours: $totalHours"
        }

        return view
    }
    ///Generates a report for the current month
    private fun monthlyReport(composeView: ComposeView) {
        val startDate = LocalDate.now().withDayOfMonth(1).toString() // Start date of the month
        val endDate = LocalDate.now().withDayOfMonth(LocalDate.now().lengthOfMonth()).toString() // End date of the month

        generateReport(composeView,startDate,endDate)
    }

    // Function to check if all data is retrieved and append remaining data
    fun checkAndAppendRemainingData(csvContent: StringBuilder, userId: String, currentDate: String) {

        if (totalHoursRetrieved && totalTrophiesRetrieved && minHoursRetrieved && maxHoursRetrieved) {
            csvContent.append("\n") // Add line break after each task's data
            val file = context?.getExternalFilesDir(null)?.let { externalFilesDir ->
                File(externalFilesDir, "user_data.csv")
            }
            file?.writeText(csvContent.toString())

            // Notify the user that export is completed
            Toast.makeText(context, "User data exported successfully", Toast.LENGTH_SHORT).show()

            try {
                // Launch an intent to open the exported CSV file
                file?.let { safeFile ->
                    context?.let { safeContext ->
                        val uri = FileProvider.getUriForFile(safeContext, "com.example.schedule_sheriff.fileprovider", safeFile)
                        val intent = Intent(Intent.ACTION_VIEW)
                        intent.setDataAndType(uri, "text/csv")
                        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                        safeContext.startActivity(intent)
                    }
                }
            } catch (e: ActivityNotFoundException) {
                // Handle the case where no activity is found to handle the intent
                Toast.makeText(
                    context,
                    "No app available to handle this action",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }


    private fun showDatePickerDialog(isStartDate: Boolean) {
        val calendar = Calendar.getInstance()
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH)
        val day = calendar.get(Calendar.DAY_OF_MONTH)

        val listener =
            DatePickerDialog.OnDateSetListener { _, selectedYear, selectedMonth, selectedDay ->
                val selectedDate = "$selectedYear-${selectedMonth + 1}-$selectedDay"
                if (isStartDate) {
                    startDate = selectedDate
                    startDateButton.text = startDate
                } else {
                    endDate = selectedDate
                    endDateButton.text = endDate
                }
            }

        DatePickerDialog(requireContext(), listener, year, month, day).show()
    }

    private fun generateReport(composeView: ComposeView, startDate: String, endDate: String) {
        val userId = FirebaseHelper.getCurrentUser()
        if (userId != null) {
            FirebaseHelper.getMinHours { minHours ->
                FirebaseHelper.getMaxHours { maxHours ->
                    FirebaseHelper.getAllWorkedHours(userId) { workedHoursMap ->
                        val filteredWorkedHours = workedHoursMap.filterKeys { date ->
                            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                            val start = sdf.parse(startDate)
                            val end = sdf.parse(endDate)
                            val current = sdf.parse(date)
                            current.after(start) && current.before(end)
                        }
                        composeView.setContent {
                            BarChartScreen(filteredWorkedHours, minHours, maxHours)
                        }
                    }
                }
            }
        }
    }
    ///Will navigate to Home fragment when clicked
    private fun setupBackButton(view: View) {
        val backButton = view.findViewById<ImageView>(R.id.BtnBackReport)
        backButton.setOnClickListener {
            // Navigate to the ProfileOverview fragment
            findNavController().navigate(R.id.navigation_home)
        }
    }


    @Composable
    fun BarChartScreen(workedHours: Map<String, String>, minHours: String?, maxHours: String?) {
        Column(
            modifier = Modifier
                .padding(horizontal = 16.dp)
                .fillMaxWidth()
        ) {
            Text(
                text = "Worked Hours Bar Chart",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .padding(bottom = 20.dp)
                    .fillMaxWidth(),
                textAlign = TextAlign.Center
            )
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(400.dp)
            ) {
                val maxValue = timeToMinutes(maxHours ?: "00:00:00") // Use maxHours for calculating the max value
                val maxY = size.height
                val barWidth = (size.width - 16.dp.toPx()) / (workedHours.size + 1).toFloat()
                val barSpacing = barWidth / 5

                // Draw bars for worked hours
                workedHours.entries.sortedBy { it.key }.forEachIndexed { index, entry ->
                    val x = 16.dp.toPx() + (index + 1) * (barWidth + barSpacing) - ((barWidth / 2) + 10.dp.toPx())
                    val barHeight = timeToMinutes(entry.value).toFloat() / maxValue.toFloat() * maxY
                    drawRect(
                        color = Gray,
                        topLeft = Offset(x - barWidth / 2, maxY - barHeight),
                        size = Size(barWidth, barHeight)
                    )

                    val textX = x
                    val textY = maxY
                    drawContext.canvas.nativeCanvas.drawText(entry.key, textX, textY, Paint().apply {
                        textSize = 12.sp.toPx()
                        textAlign = Paint.Align.CENTER
                    })

                    val textX2 = x
                    val textY2 = maxY - barHeight - 8.dp.toPx()
                    drawContext.canvas.nativeCanvas.drawText(entry.value, textX2, textY2, Paint().apply {
                        textSize = 12.sp.toPx()
                        textAlign = Paint.Align.CENTER
                    })
                }

                // Draw lines for min and max hours if available
                minHours?.let { min ->
                    val minLineY = maxY - timeToMinutes(min) / maxValue.toFloat() * maxY
                    drawLine(
                        color = Red,
                        start = Offset(0f, minLineY),
                        end = Offset(size.width, minLineY),
                        strokeWidth = 2.dp.toPx()
                    )
                }

                maxHours?.let { max ->
                    val maxLineY = maxY - timeToMinutes(max) / maxValue.toFloat() * maxY
                    drawLine(
                        color = Blue,
                        start = Offset(0f, maxLineY),
                        end = Offset(size.width, maxLineY),
                        strokeWidth = 2.dp.toPx()
                    )
                }

                // Draw labels for "Dates" and "Hours"
                val textWidth = "Dates".length * 12.sp.toPx()
                val textHeight = 12.sp.toPx()
                val textX = (size.width - textWidth) / 2
                val textY = maxY + textHeight + 8.dp.toPx()
                drawContext.canvas.nativeCanvas.drawText("Dates", textX, textY, Paint().apply {
                    textSize = 12.sp.toPx()
                    textAlign = Paint.Align.CENTER
                })

                val centerX = 0f
                val centerY = size.height / 2
                drawContext.canvas.nativeCanvas.save()
                drawContext.canvas.nativeCanvas.rotate(-90f, centerX, centerY)
                drawContext.canvas.nativeCanvas.drawText("Hours", centerX, centerY, Paint().apply {
                    textSize = 12.sp.toPx()
                    textAlign = Paint.Align.CENTER
                })
                drawContext.canvas.nativeCanvas.restore()
            }
        }
    }

    private fun timeToMinutes(time: String): Int {
        val parts = time.split(":")
        return parts[0].toInt() * 60 + parts[1].toInt() + parts[2].toInt() / 60
    }
}