package de.lemke.pdfview

import android.content.Context
import android.os.AsyncTask
import com.shockwave.pdfium.PdfiumCore
import com.shockwave.pdfium.util.Size
import de.lemke.pdfview.source.DocumentSource
import java.lang.ref.WeakReference

internal class DecodingAsyncTask(
    pdfView: PDFView,
    private val pdfiumCore: PdfiumCore,
    private val docSource: DocumentSource,
    private val password: String?,
    private val userPages: IntArray?,
) : AsyncTask<Void?, Void?, Throwable?>() {
    private var cancelled: Boolean = false

    private val pdfViewReference: WeakReference<PDFView> = WeakReference(pdfView)
    private val context: Context = pdfView.context.applicationContext
    private val displayOptions = DisplayOptions(
        pdfView.swipeVertical,
        PDFSpacing(
            pdfView.pageSeparatorSpacing,
            pdfView.startSpacing,
            pdfView.endSpacing,
            pdfView.autoSpacing
        ),
        pdfView.fitEachPage,
        Size(pdfView.width, pdfView.height),
        pdfView.pageFitPolicy
    )
    private var pdfFile: PdfFile? = null

    override fun doInBackground(vararg params: Void?): Throwable? {
        if (pdfViewReference.get() == null) return NullPointerException("pdfView == null")
        try {
            val pdfDocument = docSource.createDocument(context, pdfiumCore, password)
            pdfFile = PdfFile(
                pdfiumCore,
                pdfDocument,
                userPages,
                displayOptions
            )
            return null
        } catch (t: Throwable) {
            return t
        }
    }

    override fun onPostExecute(t: Throwable?) {
        val pdfView = pdfViewReference.get()
        when {
            pdfView == null || cancelled -> pdfFile?.dispose()
            t != null -> pdfView.loadError(t)
            else -> pdfFile?.let { pdfView.loadComplete(it) }
        }
    }

    override fun onCancelled() {
        cancelled = true
        pdfFile?.dispose()
    }
}
