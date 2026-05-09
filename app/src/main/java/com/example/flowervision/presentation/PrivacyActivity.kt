package com.example.flowervision.presentation

import android.annotation.SuppressLint
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import com.example.flowervision.R
import com.github.barteksc.pdfviewer.PDFView

class PrivacyActivity : AppCompatActivity() {

    @SuppressLint("MissingInflatedId")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_privacy)
        setSupportActionBar(findViewById<Toolbar>(R.id.toolbar))

        val pdfView = findViewById<PDFView>(R.id.pdfView)
        pdfView.fromAsset("").load()
    }
}