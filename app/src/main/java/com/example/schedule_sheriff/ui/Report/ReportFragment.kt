package com.example.schedule_sheriff.ui.Report

import android.app.DatePickerDialog
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.Toast
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.fragment.app.Fragment
import co.yml.charts.axis.AxisData
import co.yml.charts.common.model.Point
import co.yml.charts.ui.linechart.LineChart
import co.yml.charts.ui.linechart.model.GridLines
import co.yml.charts.ui.linechart.model.Line
import co.yml.charts.ui.linechart.model.LineChartData
import co.yml.charts.ui.linechart.model.LinePlotData
import co.yml.charts.ui.linechart.model.LineStyle
import co.yml.charts.ui.linechart.model.LineType
import com.example.schedule_sheriff.FirebaseHelper
import com.example.schedule_sheriff.R
import java.io.File
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class ReportFragment : Fragment() {

    //Variables
    private lateinit var startDateButton: Button
    private lateinit var endDateButton: Button
    private var startDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
    private var endDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        // Inflate the layout for this fragment
        val view = inflater.inflate(R.layout.fragment_report, container, false)

        // Initialize views
        startDateButton = view.findViewById(R.id.startDateButton)
        endDateButton = view.findViewById(R.id.endDateButton)
        val composeView = view.findViewById<ComposeView>(R.id.compose_view)

        startDateButton.setOnClickListener {
            showDatePickerDialog(true)
        }
        endDateButton.setOnClickListener {
            showDatePickerDialog(false)
        }

        val exportButton = view.findViewById<Button>(R.id.exportBtn)
        exportButton.setOnClickListener {
            val userId = FirebaseHelper.getCurrentUser()
            if (userId != null) {
                FirebaseHelper.getTotalHours { totalHours ->
                    if (totalHours != null) {
                        FirebaseHelper.getMinHours { minHours ->
                            FirebaseHelper.getMaxHours { maxHours ->
                                composeView.setContent {
                                    LineChartScreen(startDate, endDate, totalHours, minHours, maxHours)
                                }
                            }
                        }
                    }
                }

                FirebaseHelper.getCategoriesWithData { categoryDataList ->
                    val csvContent = StringBuilder()
                    csvContent.append("Category,Task Name,Task Description\n")
                    categoryDataList.forEach { categoryData ->
                        val categoryName = categoryData.categoryName
                        categoryData.tasks.forEach { task ->
                            val taskName = task.task_name
                            val taskDescription = task.task_description
                            csvContent.append("$categoryName,$taskName,$taskDescription\n")
                        }
                    }

                    val file = context?.getExternalFilesDir(null)?.let { externalFilesDir ->
                        File(externalFilesDir, "user_data.csv")
                    }
                    file?.writeText(csvContent.toString())

                    Toast.makeText(context, "User data exported successfully", Toast.LENGTH_SHORT).show()

                    file?.let { safeFile ->
                        context?.let { safeContext ->
                            val uri = FileProvider.getUriForFile(safeContext, "com.example.schedule_sheriff.fileprovider", safeFile)
                            val intent = Intent(Intent.ACTION_VIEW)
                            intent.setDataAndType(uri, "text/csv")
                            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                            safeContext.startActivity(intent)
                        }
                    }
                }
            } else {
                // Handle case where no user is signed in
                // You might want to show an error message or take appropriate action
            }
        }

        composeView.setContent {
            LineChartScreen(startDate, endDate)
        }

        return view
    }

    private fun showDatePickerDialog(isStartDate: Boolean) {
        val calendar = Calendar.getInstance()
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH)
        val day = calendar.get(Calendar.DAY_OF_MONTH)

        val listener = DatePickerDialog.OnDateSetListener { _, selectedYear, selectedMonth, selectedDay ->
            val selectedDate = "$selectedYear-${selectedMonth + 1}-$selectedDay"
            if (isStartDate) {
                startDate = selectedDate
                startDateButton.text = startDate
            } else {
                endDate = selectedDate
                endDateButton.text = endDate
            }

            view?.findViewById<ComposeView>(R.id.compose_view)?.setContent {
                LineChartScreen(startDate, endDate)
            }
        }

        DatePickerDialog(requireContext(), listener, year, month, day).show()
    }

    @Composable
    fun LineChartScreen(startDate: String, endDate: String, totalHours: Double? = 0.0, minHours: Double? = 0.0, maxHours: Double? = 0.0) {
        // Fetch data points based on the selected date range
        val dataPoints = fetchData(startDate, endDate, totalHours, minHours, maxHours)

        // Construct x-axis data
        val xAxisData = AxisData.Builder()
            .axisStepSize(1.dp)
            .backgroundColor(Color.Transparent)
            .labelData { i -> i.toString() }
            .labelAndAxisLinePadding(15.dp)
            .axisLineColor(MaterialTheme.colorScheme.tertiary)
            .axisLabelColor(MaterialTheme.colorScheme.tertiary)
            .axisLabelDescription { "Selected Period" }
            .build()

        // Construct y-axis data
        val yAxisData = AxisData.Builder()
            .steps(10)
            .backgroundColor(Color.Transparent)
            .labelAndAxisLinePadding(20.dp)
            .labelData { i -> (i * 10).toString() }
            .axisLineColor(MaterialTheme.colorScheme.tertiary)
            .axisLabelColor(MaterialTheme.colorScheme.tertiary)
            .axisLabelDescription { "Total Hours Worked" }
            .build()

        // Construct line plot data
        val linePlotData = LinePlotData(
            lines = listOf(
                Line(
                    dataPoints = dataPoints,
                    lineStyle = LineStyle(color = Color.Blue, lineType = LineType.SmoothCurve())
                )
            )
        )

        // Construct line chart data
        val lineChartData = LineChartData(
            linePlotData = linePlotData,
            backgroundColor = MaterialTheme.colorScheme.surface,
            xAxisData = xAxisData,
            yAxisData = yAxisData,
            gridLines = GridLines(color = MaterialTheme.colorScheme.outline)
        )

        // Display the line chart
        LineChart(
            modifier = Modifier
                .fillMaxWidth()
                .height(300.dp),
            lineChartData = lineChartData
        )
    }

    private fun fetchData(startDate: String, endDate: String, totalHours: Double?, minHours: Double?, maxHours: Double?): List<Point> {
        val dataPoints = mutableListOf<Point>()
        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val calendar = Calendar.getInstance()

        calendar.time = dateFormat.parse(startDate)!!
        while (calendar.time <= dateFormat.parse(endDate)!!) {
            val xValue = calendar.get(Calendar.DAY_OF_MONTH).toFloat()
            val yValue = (0..24).random().toFloat()
            dataPoints.add(Point(xValue, yValue))
            calendar.add(Calendar.DAY_OF_MONTH, 1)
        }
        return dataPoints
    }
}
