package fr.juliendufresne.cqrsnav

import com.intellij.psi.util.PsiTreeUtil
import com.intellij.util.indexing.DataIndexer
import com.intellij.util.indexing.DefaultFileTypeSpecificInputFilter
import com.intellij.util.indexing.FileBasedIndex
import com.intellij.util.indexing.FileContent
import com.intellij.util.indexing.ID
import com.intellij.util.indexing.ScalarIndexExtension
import com.intellij.util.io.EnumeratorStringDescriptor
import com.intellij.util.io.KeyDescriptor
import com.jetbrains.php.lang.PhpFileType
import com.jetbrains.php.lang.psi.elements.PhpClass

/**
 * Maps the fully qualified name of a message to the PHP files declaring a method that may handle it.
 *
 * Indexing only sees one file at a time and cannot resolve parent classes, so the index stores a superset of the
 * handlers (see [MessageHandlers.candidateMessageFqns]). Lookups confirm each candidate with
 * [MessageHandlers.findMessageFqns]. The IDE re-indexes only the files that change, which keeps lookups cheap.
 */
class MessageHandlerIndex : ScalarIndexExtension<String>() {

    override fun getName(): ID<String, Void> = NAME

    override fun getIndexer() = DataIndexer<String, Void?, FileContent> { input ->
        val text = input.contentAsText
        if (MARKERS.none { text.contains(it) }) return@DataIndexer emptyMap()

        val keys = hashMapOf<String, Void?>()
        PsiTreeUtil.findChildrenOfType(input.psiFile, PhpClass::class.java).forEach { phpClass ->
            MessageHandlers.candidateMessageFqns(phpClass).forEach { keys[it] = null }
        }
        keys
    }

    override fun getKeyDescriptor(): KeyDescriptor<String> = EnumeratorStringDescriptor.INSTANCE

    // Bump whenever the indexed data changes, so the IDE rebuilds the index.
    override fun getVersion() = 1

    override fun getInputFilter(): FileBasedIndex.InputFilter = DefaultFileTypeSpecificInputFilter(PhpFileType.INSTANCE)

    override fun dependsOnFileContent() = true

    companion object {
        val NAME: ID<String, Void> = ID.create("fr.juliendufresne.cqrsnav.messageHandlers")

        /** A file can only declare a handler if it mentions one of these. */
        private val MARKERS = listOf("__invoke", "AsMessageHandler", "AsEventListener", "getSubscribedEvents")
    }
}
