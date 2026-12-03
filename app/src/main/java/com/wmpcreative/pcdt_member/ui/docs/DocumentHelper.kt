package com.wmpcreative.pcdt_member.ui.docs

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import com.wmpcreative.pcdt_member.data.repo.MemberRepository
import java.io.File

suspend fun openMemberDocument(
    context: Context,
    memberRepository: MemberRepository,
    type: String,
    id: Int,
    fileName: String,
) {
    val bytes = memberRepository.downloadDocument(type, id)
    val dir = File(context.cacheDir, "docs").apply { mkdirs() }
    val file = File(dir, fileName)
    file.writeBytes(bytes)
    val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    val intent = Intent(Intent.ACTION_VIEW).apply {
        setDataAndType(uri, "application/pdf")
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    context.startActivity(Intent.createChooser(intent, "Open document"))
}
