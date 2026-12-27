package com.chandilab.app.ui.viewmodel

import android.net.Uri
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.chandilab.app.AppContainer
import com.chandilab.app.data.db.SampleEntity
import com.chandilab.app.data.repository.PendingImageDraft
import com.chandilab.app.domain.Calculations
import com.chandilab.app.domain.Formatters
import com.chandilab.app.domain.LiveCalculationResult
import com.chandilab.app.domain.OrnamentTypes
import com.chandilab.app.domain.PaymentMode
import com.chandilab.app.domain.ReferenceHint
import com.chandilab.app.domain.SampleItem
import com.chandilab.app.domain.TestMode
import com.chandilab.app.domain.ValidationErrors
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.io.File

data class NewTestUiState(
    val editingSampleId: Long? = null,
    val editingReportNo: String? = null,
    val editingCreatedAt: Long? = null,
    val customerName: String = "",
    val customerPhone: String = "",
    val customerVillage: String = "",
    val ornamentType: String = "Anklet/Payal",
    val customOrnamentType: String = "",
    val description: String = "",
    val pieces: Int = 1,
    val grossWeightStr: String = "",
    val certificateRequested: Boolean = false,
    val keptByLabStr: String = "2.500",
    val defaultKeptTestOnlyG: Double = 2.5,
    val defaultKeptWithCertG: Double = 4.5,
    val sikaaStr: String = "100",
    val testWeightStr: String = "1.000",
    val chemicalReadingStr: String = "",
    val testingFeeStr: String = "0",
    val amountPaidStr: String = "0",
    val paymentMode: PaymentMode = PaymentMode.CASH,
    val testedBy: String = "",
    val notes: String = "",
    val images: List<PendingImageDraft> = emptyList(),
    val errors: ValidationErrors = ValidationErrors(),
    val liveResult: LiveCalculationResult = LiveCalculationResult(0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, false),
    val showValidation: Boolean = false,
    val silverRatePerGram: Double = 98.50,
    val isSaving: Boolean = false,
    val savedSampleId: Long? = null
) {
    val effectiveOrnamentType: String
        get() = if (ornamentType == "Other") customOrnamentType.trim() else ornamentType

    val latestCertificateImage: PendingImageDraft?
        get() = images.lastOrNull { it.isCertificate }
}

class NewTestViewModel(
    private val savedStateHandle: SavedStateHandle,
    private val container: AppContainer,
    private val editSampleId: Long?,
    private val duplicateSampleId: Long?
) : ViewModel() {

    private val repo = container.repository
    private val _state = MutableStateFlow(NewTestUiState())
    val state: StateFlow<NewTestUiState> = _state.asStateFlow()

    private val _referenceHint = MutableStateFlow<ReferenceHint?>(null)
    val referenceHint: StateFlow<ReferenceHint?> = _referenceHint.asStateFlow()

    private var allSamplesCache: List<SampleItem> = emptyList()

    init {
        viewModelScope.launch {
            val settings = repo.settingsFlow.first()
            allSamplesCache = repo.sampleItemsFlow.first()
            val restoredName = savedStateHandle.get<String>("customerName")
            when {
                editSampleId != null && editSampleId > 0L && restoredName == null ->
                    loadSample(editSampleId, false, settings.silverRatePerGram, settings.defaultKeptTestOnlyG, settings.defaultKeptWithCertG, settings.defaultSikaa)
                duplicateSampleId != null && duplicateSampleId > 0L && restoredName == null ->
                    loadSample(duplicateSampleId, true, settings.silverRatePerGram, settings.defaultKeptTestOnlyG, settings.defaultKeptWithCertG, settings.defaultSikaa)
                restoredName != null ->
                    restoreFromSavedState(settings.silverRatePerGram, settings.defaultKeptTestOnlyG, settings.defaultKeptWithCertG)
                else -> {
                    val feeStr = formatMoneyInput(settings.defaultTestingFee)
                    _state.value = _state.value.copy(
                        sikaaStr = formatSikaaInput(settings.defaultSikaa),
                        testWeightStr = Formatters.gramsPlain(settings.defaultSampleWeightG),
                        keptByLabStr = Formatters.gramsPlain(settings.defaultKeptTestOnlyG),
                        defaultKeptTestOnlyG = settings.defaultKeptTestOnlyG,
                        defaultKeptWithCertG = settings.defaultKeptWithCertG,
                        testingFeeStr = feeStr,
                        amountPaidStr = feeStr,
                        testedBy = settings.ownerName,
                        silverRatePerGram = settings.silverRatePerGram
                    )
                    recompute()
                }
            }
        }
    }

    private fun loadSample(
        id: Long,
        isDuplicate: Boolean,
        silverRate: Double,
        defaultTestOnlyG: Double,
        defaultWithCertG: Double,
        defaultSikaa: Double
    ) {
        val found = allSamplesCache.firstOrNull { it.id == id } ?: return
        val s = found.sample
        val isCustom = !OrnamentTypes.PRESETS.contains(s.ornamentType)
        val testWt = s.beforeTestWeightG.takeIf { it > 0.0 } ?: s.sampleTakenG.takeIf { it > 0.0 } ?: 1.0
        _state.value = NewTestUiState(
            editingSampleId = if (isDuplicate) null else s.id,
            editingReportNo = if (isDuplicate) null else s.reportNo,
            editingCreatedAt = if (isDuplicate) null else s.createdAt,
            customerName = found.customer.name,
            customerPhone = found.customer.phone,
            customerVillage = found.customer.village,
            ornamentType = if (isCustom) "Other" else s.ornamentType,
            customOrnamentType = if (isCustom) s.ornamentType else "",
            description = s.description,
            pieces = s.pieces,
            grossWeightStr = Formatters.gramsPlain(s.grossWeightG),
            certificateRequested = s.certificateRequested,
            keptByLabStr = Formatters.gramsPlain(s.keptByLabG),
            defaultKeptTestOnlyG = defaultTestOnlyG,
            defaultKeptWithCertG = defaultWithCertG,
            sikaaStr = formatSikaaInput(if (s.sikaaValue > 0.0) s.sikaaValue else defaultSikaa),
            testWeightStr = Formatters.gramsPlain(testWt),
            chemicalReadingStr = if (!isDuplicate && s.chemicalReading > 0.0) Formatters.gramsPlain(s.chemicalReading) else "",
            testingFeeStr = formatMoneyInput(s.testingFee),
            amountPaidStr = formatMoneyInput(s.amountPaid),
            paymentMode = PaymentMode.fromString(s.paymentMode),
            testedBy = s.testedBy,
            notes = s.notes,
            images = if (isDuplicate) emptyList() else found.images.map {
                PendingImageDraft(it.id, it.filePath, it.caption, it.isCover, it.isCertificate)
            },
            silverRatePerGram = silverRate
        )
        persistDraft()
        recompute()
        updateReferencePanel()
    }

    private fun restoreFromSavedState(silverRate: Double, defaultTestOnlyG: Double, defaultWithCertG: Double) {
        _state.value = _state.value.copy(
            customerName = savedStateHandle["customerName"] ?: "",
            customerPhone = savedStateHandle["customerPhone"] ?: "",
            customerVillage = savedStateHandle["customerVillage"] ?: "",
            ornamentType = savedStateHandle["ornamentType"] ?: "Anklet/Payal",
            customOrnamentType = savedStateHandle["customOrnamentType"] ?: "",
            description = savedStateHandle["description"] ?: "",
            pieces = savedStateHandle["pieces"] ?: 1,
            grossWeightStr = savedStateHandle["grossWeightStr"] ?: "",
            certificateRequested = savedStateHandle["certificateRequested"] ?: false,
            keptByLabStr = savedStateHandle["keptByLabStr"] ?: Formatters.gramsPlain(defaultTestOnlyG),
            defaultKeptTestOnlyG = defaultTestOnlyG,
            defaultKeptWithCertG = defaultWithCertG,
            sikaaStr = savedStateHandle["sikaaStr"] ?: "100",
            testWeightStr = savedStateHandle["testWeightStr"] ?: "1.000",
            chemicalReadingStr = savedStateHandle["chemicalReadingStr"] ?: "",
            testingFeeStr = savedStateHandle["testingFeeStr"] ?: "0",
            amountPaidStr = savedStateHandle["amountPaidStr"] ?: "0",
            paymentMode = PaymentMode.fromString(savedStateHandle["paymentMode"] ?: "CASH"),
            testedBy = savedStateHandle["testedBy"] ?: "",
            notes = savedStateHandle["notes"] ?: "",
            silverRatePerGram = silverRate
        )
        recompute()
        updateReferencePanel()
    }

    private fun persistDraft() {
        val st = _state.value
        savedStateHandle["customerName"] = st.customerName
        savedStateHandle["customerPhone"] = st.customerPhone
        savedStateHandle["customerVillage"] = st.customerVillage
        savedStateHandle["ornamentType"] = st.ornamentType
        savedStateHandle["customOrnamentType"] = st.customOrnamentType
        savedStateHandle["description"] = st.description
        savedStateHandle["pieces"] = st.pieces
        savedStateHandle["grossWeightStr"] = st.grossWeightStr
        savedStateHandle["certificateRequested"] = st.certificateRequested
        savedStateHandle["keptByLabStr"] = st.keptByLabStr
        savedStateHandle["sikaaStr"] = st.sikaaStr
        savedStateHandle["testWeightStr"] = st.testWeightStr
        savedStateHandle["chemicalReadingStr"] = st.chemicalReadingStr
        savedStateHandle["testingFeeStr"] = st.testingFeeStr
        savedStateHandle["amountPaidStr"] = st.amountPaidStr
        savedStateHandle["paymentMode"] = st.paymentMode.name
        savedStateHandle["testedBy"] = st.testedBy
        savedStateHandle["notes"] = st.notes
    }

    fun updateField(transform: (NewTestUiState) -> NewTestUiState) {
        _state.value = transform(_state.value)
        persistDraft()
        recompute()
        updateReferencePanel()
    }

    fun setCertificateRequested(requested: Boolean) {
        updateField { st ->
            val suggestedKept = if (requested) st.defaultKeptWithCertG else st.defaultKeptTestOnlyG
            st.copy(
                certificateRequested = requested,
                keptByLabStr = Formatters.gramsPlain(suggestedKept)
            )
        }
    }

    fun selectContact(name: String, phone: String) {
        updateField { st ->
            st.copy(
                customerName = name.ifBlank { st.customerName },
                customerPhone = phone.ifBlank { st.customerPhone }
            )
        }
    }

    fun selectPaymentMode(mode: PaymentMode) = updateField { st ->
        st.copy(
            paymentMode = mode,
            amountPaidStr = when (mode) {
                PaymentMode.CASH, PaymentMode.UPI -> st.testingFeeStr
                PaymentMode.PENDING -> "0"
                PaymentMode.SPLIT -> st.amountPaidStr
            }
        )
    }

    fun reuseReferenceSample(item: SampleItem) {
        val s = item.sample
        val isCustom = !OrnamentTypes.PRESETS.contains(s.ornamentType)
        val testWt = s.beforeTestWeightG.takeIf { it > 0.0 } ?: s.sampleTakenG.takeIf { it > 0.0 } ?: 1.0
        updateField { st ->
            st.copy(
                ornamentType = if (isCustom) "Other" else s.ornamentType,
                customOrnamentType = if (isCustom) s.ornamentType else "",
                description = s.description,
                pieces = s.pieces,
                grossWeightStr = Formatters.gramsPlain(s.grossWeightG),
                certificateRequested = s.certificateRequested,
                keptByLabStr = Formatters.gramsPlain(s.keptByLabG),
                testWeightStr = Formatters.gramsPlain(testWt),
                chemicalReadingStr = ""
            )
        }
    }

    fun addPhotoFromUri(uri: Uri, isCertificate: Boolean = false) = viewModelScope.launch {
        val path = container.imageStorage.compressAndSaveFromUri(uri) ?: return@launch
        _state.value = _state.value.let { st ->
            val hasRegularCover = st.images.any { img -> img.isCover && !img.isCertificate }
            val draft = PendingImageDraft(
                filePath = path,
                caption = if (isCertificate) "Certificate" else "",
                isCover = !isCertificate && !hasRegularCover,
                isCertificate = isCertificate
            )
            st.copy(images = st.images + draft)
        }
    }

    fun addPhotoFromCameraFile(file: File, isCertificate: Boolean = false) = viewModelScope.launch {
        val path = container.imageStorage.compressAndSaveFromUri(Uri.fromFile(file))
        file.delete()
        if (path != null) {
            _state.value = _state.value.let { st ->
                val hasRegularCover = st.images.any { img -> img.isCover && !img.isCertificate }
                val draft = PendingImageDraft(
                    filePath = path,
                    caption = if (isCertificate) "Certificate" else "",
                    isCover = !isCertificate && !hasRegularCover,
                    isCertificate = isCertificate
                )
                st.copy(images = st.images + draft)
            }
        }
    }

    fun removePhoto(index: Int) {
        val cur = _state.value.images.toMutableList()
        if (index !in cur.indices) return
        val removed = cur.removeAt(index)
        if (removed.isCover && cur.isNotEmpty()) {
            val nextIdx = cur.indexOfFirst { !it.isCertificate }.takeIf { it >= 0 } ?: 0
            cur[nextIdx] = cur[nextIdx].copy(isCover = true)
        }
        _state.value = _state.value.copy(images = cur)
    }

    fun setCoverPhoto(index: Int) {
        _state.value = _state.value.copy(
            images = _state.value.images.mapIndexed { i, img -> img.copy(isCover = i == index) }
        )
    }

    fun updatePhotoCaption(index: Int, caption: String) {
        _state.value = _state.value.copy(
            images = _state.value.images.mapIndexed { i, img -> if (i == index) img.copy(caption = caption) else img }
        )
    }

    fun resetForAnother() = viewModelScope.launch {
        val settings = repo.settingsFlow.first()
        allSamplesCache = repo.sampleItemsFlow.first()
        val feeStr = formatMoneyInput(settings.defaultTestingFee)
        _state.value = NewTestUiState(
            sikaaStr = formatSikaaInput(settings.defaultSikaa),
            testWeightStr = Formatters.gramsPlain(settings.defaultSampleWeightG),
            keptByLabStr = Formatters.gramsPlain(settings.defaultKeptTestOnlyG),
            defaultKeptTestOnlyG = settings.defaultKeptTestOnlyG,
            defaultKeptWithCertG = settings.defaultKeptWithCertG,
            testingFeeStr = feeStr,
            amountPaidStr = feeStr,
            testedBy = settings.ownerName,
            silverRatePerGram = settings.silverRatePerGram
        )
        _referenceHint.value = null
        persistDraft()
        recompute()
    }

    fun save() {
        if (_state.value.isSaving) return
        recompute()
        val refreshed = _state.value
        if (refreshed.errors.hasErrors) {
            _state.value = refreshed.copy(showValidation = true)
            return
        }
        _state.value = refreshed.copy(isSaving = true)
        viewModelScope.launch {
            val r = refreshed.liveResult
            val testWt = refreshed.testWeightStr.toDoubleOrNull() ?: 0.0
            val savedId = repo.saveSampleWithImages(
                existingSampleId = refreshed.editingSampleId,
                existingReportNo = refreshed.editingReportNo,
                existingCreatedAt = refreshed.editingCreatedAt,
                customerName = refreshed.customerName,
                customerPhone = refreshed.customerPhone,
                customerVillage = refreshed.customerVillage,
                sampleBuilder = { custId, reportNo, createdAt ->
                    SampleEntity(
                        id = refreshed.editingSampleId ?: 0L,
                        reportNo = reportNo,
                        customerId = custId,
                        ornamentType = refreshed.effectiveOrnamentType,
                        description = refreshed.description.trim(),
                        pieces = refreshed.pieces,
                        grossWeightG = refreshed.grossWeightStr.toDoubleOrNull() ?: 0.0,
                        sampleTakenG = testWt,
                        keptByLabG = refreshed.keptByLabStr.toDoubleOrNull() ?: 0.0,
                        testMode = TestMode.SIKAA_TITRATION.name,
                        beforeTestWeightG = testWt,
                        afterTestPureSilverG = 0.0,
                        sikaaValue = refreshed.sikaaStr.toDoubleOrNull() ?: 100.0,
                        chemicalReading = refreshed.chemicalReadingStr.toDoubleOrNull() ?: 0.0,
                        certificateRequested = refreshed.certificateRequested,
                        purityPercent = r.purityPercent,
                        fineSilverG = r.fineSilverG,
                        testingFee = refreshed.testingFeeStr.toDoubleOrNull() ?: 0.0,
                        amountPaid = refreshed.amountPaidStr.toDoubleOrNull() ?: 0.0,
                        paymentMode = refreshed.paymentMode.name,
                        testedBy = refreshed.testedBy.trim(),
                        notes = refreshed.notes.trim(),
                        createdAt = createdAt
                    )
                },
                pendingImages = refreshed.images
            )
            _state.value = _state.value.copy(isSaving = false, savedSampleId = savedId)
        }
    }

    private fun recompute() {
        val st = _state.value
        val (errors, result) = Calculations.validateAndComputeSikaa(
            customerName = st.customerName,
            ornamentType = st.effectiveOrnamentType,
            pieces = st.pieces,
            grossWeightStr = st.grossWeightStr,
            sampleTakenStr = st.testWeightStr,
            keptByLabStr = st.keptByLabStr,
            sikaaStr = st.sikaaStr,
            testWeightStr = st.testWeightStr,
            chemicalReadingStr = st.chemicalReadingStr,
            testingFeeStr = st.testingFeeStr,
            amountPaidStr = st.amountPaidStr,
            silverRatePerGram = st.silverRatePerGram
        )
        _state.value = st.copy(errors = errors, liveResult = result)
    }

    private fun updateReferencePanel() {
        val st = _state.value
        val nameKey = st.customerName.trim().lowercase()
        val orn = st.effectiveOrnamentType.trim().lowercase()
        if (nameKey.length < 2 || orn.isEmpty()) {
            _referenceHint.value = null
            return
        }
        _referenceHint.value = Calculations.buildReferenceHint(
            allSamplesCache.filter {
                it.customer.name.trim().lowercase() == nameKey &&
                    it.sample.ornamentType.trim().lowercase() == orn &&
                    it.id != st.editingSampleId
            }
        )
    }

    private fun formatSikaaInput(v: Double): String =
        if (v % 1.0 == 0.0) v.toInt().toString() else String.format("%.2f", v)

    private fun formatMoneyInput(v: Double): String =
        if (v % 1.0 == 0.0) v.toInt().toString() else String.format("%.2f", v)
}
