package com.example.activosugc.util

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.widget.Toast
import com.example.activosugc.model.Activo
import com.example.activosugc.model.Usuario
import java.io.File
import java.io.FileOutputStream

object PdfExporter {
    fun generateAssetReport(context: Context, assets: List<Activo>, users: List<Usuario>) {
        val pdfDocument = PdfDocument()
        val paint = Paint()
        val titlePaint = Paint()
        val headerPaint = Paint()
        
        // Configuración de página
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create() // Tamaño A4
        val page = pdfDocument.startPage(pageInfo)
        val canvas: Canvas = page.canvas
        
        // Título
        titlePaint.textSize = 24f
        titlePaint.isFakeBoldText = true
        canvas.drawText("Reporte de Inventario y Asignaciones - UGC", 50f, 50f, titlePaint)
        
        headerPaint.textSize = 10f
        headerPaint.isFakeBoldText = true
        
        paint.textSize = 9f
        var yPosition = 100f
        
        // Cabecera de tabla
        canvas.drawText("Nombre / Equipo", 50f, yPosition, headerPaint)
        canvas.drawText("Categoría", 180f, yPosition, headerPaint)
        canvas.drawText("Estado", 280f, yPosition, headerPaint)
        canvas.drawText("Responsable", 360f, yPosition, headerPaint)
        canvas.drawText("Fecha Asig.", 480f, yPosition, headerPaint)
        
        yPosition += 15f
        canvas.drawLine(50f, yPosition, 550f, yPosition, paint)
        yPosition += 20f
        
        // Contenido
        for (activo in assets) {
            if (yPosition > 800) break
            
            val userName = users.find { it.id == activo.usuarioAsignadoId }?.nombre ?: "Sin asignar"
            val fecha = activo.fechaAsignacion ?: "N/A"
            
            canvas.drawText(activo.nombre, 50f, yPosition, paint)
            canvas.drawText(activo.categoria, 180f, yPosition, paint)
            canvas.drawText(activo.estado, 280f, yPosition, paint)
            canvas.drawText(userName, 360f, yPosition, paint)
            canvas.drawText(fecha, 480f, yPosition, paint)
            
            yPosition += 25f
        }
        
        pdfDocument.finishPage(page)
        
        // Guardar archivo
        val filePath = File(context.getExternalFilesDir(null), "Reporte_Inventario_Responsables.pdf")
        try {
            pdfDocument.writeTo(FileOutputStream(filePath))
            Toast.makeText(context, "Reporte PDF generado y guardado", Toast.LENGTH_LONG).show()
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(context, "Error al generar PDF", Toast.LENGTH_SHORT).show()
        }
        
        pdfDocument.close()
    }
}
