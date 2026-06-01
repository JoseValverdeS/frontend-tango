package cr.una.example.pai.presentation.ui.state

import java.util.Date

data class SubjectFormState(
    val title: String,
    val period: String,
    val hours: Int,
    val startDate: Date,
    val endDate: Date,
    val professor: String = "",
    val code: String = ""
)
