package com.example.data.model

data class QuranEntry(
    val id: Int,
    val numberLabel: String,
    val text: String
)

data class PdfHadisEntry(
    val id: Int,
    val numberLabel: String,
    val section: String,
    val title: String,
    val text: String,
    val reference: String
)

data class JummahItem(
    val number: Int,
    val numberLabel: String,
    val text: String
)

data class JummahContent(
    val title: String,
    val items: List<JummahItem>,
    val evidencesTitle: String,
    val evidences: List<String>
)

data class SunnahEntry(
    val id: Int,
    val numberLabel: String,
    val title: String,
    val points: List<String>,
    val reference: String
)
