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
    val sampleTakenStr: String = "1.000",
    val keptByLabStr: String = "0.250",
    val testMode: TestMode = TestMode.WEIGHT_BASED,
    val beforeTestStr: String = "1.000",
    val afterTestStr: String = "",
    val directPurityStr: String = "",
    val testingFeeStr: String = "100",
    val amountPaidStr: String = "100",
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
                editSampleId != null && editSampleId > 0L && restoredName == null -> loadSample(editSampleId, false, settings.silverRatePerGram)
                duplicateSampleId != null && duplicateSampleId > 0L && restoredName == null -> loadSample(duplicateSampleId, true, settings.silverRatePerGram)
                restoredName != null -> restoreFromSavedState(settings.silverRatePerGram)
                else -> {
                    _state.value = _state.value.copy(
                        sampleTakenStr = Formatters.gramsPlain(settings.defaultSampleWeightG),
                        beforeTestStr = Formatters.gramsPlain(settings.defaultSampleWeightG),
                        testingFeeStr = settings.defaultTestingFee.toInt().toString(),
                        amountPaidStr = settings.defaultTestingFee.toInt().toString(),
                        testedBy = settings.ownerName,
                        silverRatePerGram = settings.silverRatePerGram
                    )
                    recompute()
                }
            }
        }
    }

    private fun loadSample(id: Long, isDuplicate: Boolean, silverRate: Double) {
        val found = allSamplesCache.firstOrNull { it.id == id } ?: return
        val s = found.sample; val mode = TestMode.fromString(s.testMode)
        val isCustom = !OrnamentTypes.PRESETS.contains(s.ornamentType)
        _state.value = NewTestUiState(
            editingSampleId = if (isDuplicate) null else s.id,
            editingReportNo = if (isDuplicate) null else s.reportNo,
            editingCreatedAt = if (isDuplicate) null else s.createdAt,
            customerName = found.customer.name, customerPhone = found.customer.phone, customerVillage = found.customer.village,
            ornamentType = if (isCustom) "Other" else s.ornamentType, customOrnamentType = if (isCustom) s.ornamentType else "",
            description = s.description, pieces = s.pieces,
            grossWeightStr = Formatters.gramsPlain(s.grossWeightG), sampleTakenStr = Formatters.gramsPlain(s.sampleTakenG), keptByLabStr = Formatters.gramsPlain(s.keptByLabG),
            testMode = mode,
            beforeTestStr = if (s.beforeTestWeightG > 0) Formatters.gramsPlain(s.beforeTestWeightG) else "",
            afterTestStr = if (!isDuplicate && s.afterTestPureSilverG > 0) Formatters.gramsPlain(s.afterTestPureSilverG) else "",
            directPurityStr = if (!isDuplicate && mode == TestMode.DIRECT_PERCENT) String.format("%.2f", s.purityPercent) else "",
            testingFeeStr = if (s.testingFee % 1.0 == 0.0) s.testingFee.toInt().toString() else s.testingFee.toString(),
            amountPaidStr = if (s.amountPaid % 1.0 == 0.0) s.amountPaid.toInt().toString() else s.amountPaid.toString(),
            paymentMode = PaymentMode.fromString(s.paymentMode), testedBy = s.testedBy, notes = s.notes,
            images = if (isDuplicate) emptyList() else found.images.map { PendingImageDraft(it.id, it.filePath, it.caption, it.isCover) },
            silverRatePerGram = silverRate
        )
        persistDraft(); recompute(); updateReferencePanel()
    }

    private fun restoreFromSavedState(silverRate: Double) {
        _state.value = _state.value.copy(
            customerName = savedStateHandle["customerName"] ?: "", customerPhone = savedStateHandle["customerPhone"] ?: "",
            customerVillage = savedStateHandle["customerVillage"] ?: "", ornamentType = savedStateHandle["ornamentType"] ?: "Anklet/Payal",
            customOrnamentType = savedStateHandle["customOrnamentType"] ?: "", description = savedStateHandle["description"] ?: "",
            pieces = savedStateHandle["pieces"] ?: 1, grossWeightStr = savedStateHandle["grossWeightStr"] ?: "",
            sampleTakenStr = savedStateHandle["sampleTakenStr"] ?: "1.000", keptByLabStr = savedStateHandle["keptByLabStr"] ?: "0.250",
            testMode = TestMode.fromString(savedStateHandle["testMode"] ?: "WEIGHT_BASED"),
            beforeTestStr = savedStateHandle["beforeTestStr"] ?: "", afterTestStr = savedStateHandle["afterTestStr"] ?: "",
            directPurityStr = savedStateHandle["directPurityStr"] ?: "", testingFeeStr = savedStateHandle["testingFeeStr"] ?: "100",
            amountPaidStr = savedStateHandle["amountPaidStr"] ?: "100", paymentMode = PaymentMode.fromString(savedStateHandle["paymentMode"] ?: "CASH"),
            testedBy = savedStateHandle["testedBy"] ?: "", notes = savedStateHandle["notes"] ?: "", silverRatePerGram = silverRate
        )
        recompute(); updateReferencePanel()
    }

    private fun persistDraft() {
        val st = _state.value
        savedStateHandle["customerName"] = st.customerName; savedStateHandle["customerPhone"] = st.customerPhone
        savedStateHandle["customerVillage"] = st.customerVillage; savedStateHandle["ornamentType"] = st.ornamentType
        savedStateHandle["customOrnamentType"] = st.customOrnamentType; savedStateHandle["description"] = st.description
        savedStateHandle["pieces"] = st.pieces; savedStateHandle["grossWeightStr"] = st.grossWeightStr
        savedStateHandle["sampleTakenStr"] = st.sampleTakenStr; savedStateHandle["keptByLabStr"] = st.keptByLabStr
        savedStateHandle["testMode"] = st.testMode.name; savedStateHandle["beforeTestStr"] = st.beforeTestStr
        savedStateHandle["afterTestStr"] = st.afterTestStr; savedStateHandle["directPurityStr"] = st.directPurityStr
        savedStateHandle["testingFeeStr"] = st.testingFeeStr; savedStateHandle["amountPaidStr"] = st.amountPaidStr
        savedStateHandle["paymentMode"] = st.paymentMode.name; savedStateHandle["testedBy"] = st.testedBy; savedStateHandle["notes"] = st.notes
    }

    fun updateField(transform: (NewTestUiState) -> NewTestUiState) {
        _state.value = transform(_state.value); persistDraft(); recompute(); updateReferencePanel()
    }

    fun selectPaymentMode(mode: PaymentMode) = updateField { st ->
        st.copy(paymentMode = mode, amountPaidStr = when (mode) {
            PaymentMode.CASH, PaymentMode.UPI -> st.testingFeeStr
            PaymentMode.PENDING -> "0"
            PaymentMode.SPLIT -> st.amountPaidStr
        })
    }

    fun reuseReferenceSample(item: SampleItem) {
        val s = item.sample; val isCustom = !OrnamentTypes.PRESETS.contains(s.ornamentType)
        updateField { st ->
            st.copy(
                ornamentType = if (isCustom) "Other" else s.ornamentType, customOrnamentType = if (isCustom) s.ornamentType else "",
                description = s.description, pieces = s.pieces,
                grossWeightStr = Formatters.gramsPlain(s.grossWeightG), sampleTakenStr = Formatters.gramsPlain(s.sampleTakenG),
                keptByLabStr = Formatters.gramsPlain(s.keptByLabG), beforeTestStr = Formatters.gramsPlain(s.sampleTakenG),
                afterTestStr = "", directPurityStr = ""
            )
        }
    }

    fun addPhotoFromUri(uri: Uri) = viewModelScope.launch {
        val path = container.imageStorage.compressAndSaveFromUri(uri) ?: return@launch
        _state.value = _state.value.let { it.copy(images = it.images + PendingImageDraft(filePath = path, isCover = it.images.isEmpty())) }
    }

    fun addPhotoFromCameraFile(file: File) = viewModelScope.launch {
        val path = container.imageStorage.compressAndSaveFromUri(Uri.fromFile(file)); file.delete()
        if (path != null) _state.value = _state.value.let { it.copy(images = it.images + PendingImageDraft(filePath = path, isCover = it.images.isEmpty())) }
    }

    fun removePhoto(index: Int) {
        val cur = _state.value.images.toMutableList()
        if (index !in cur.indices) return
        val removed = cur.removeAt(index)
        if (removed.isCover && cur.isNotEmpty()) cur[0] = cur[0].copy(isCover = true)
        _state.value = _state.value.copy(images = cur)
    }

    fun setCoverPhoto(index: Int) { _state.value = _state.value.copy(images = _state.value.images.mapIndexed { i, img -> img.copy(isCover = i == index) }) }
    fun updatePhotoCaption(index: Int, caption: String) { _state.value = _state.value.copy(images = _state.value.images.mapIndexed { i, img -> if (i == index) img.copy(caption = caption) else img }) }

    fun resetForAnother() = viewModelScope.launch {
        val settings = repo.settingsFlow.first()
        allSamplesCache = repo.sampleItemsFlow.first()
        _state.value = NewTestUiState(
            sampleTakenStr = Formatters.gramsPlain(settings.defaultSampleWeightG),
            beforeTestStr = Formatters.gramsPlain(settings.defaultSampleWeightG),
            testingFeeStr = settings.defaultTestingFee.toInt().toString(),
            amountPaidStr = settings.defaultTestingFee.toInt().toString(),
            testedBy = settings.ownerName, silverRatePerGram = settings.silverRatePerGram
        )
        _referenceHint.value = null; persistDraft(); recompute()
    }

    fun save() {
        if (_state.value.isSaving) return
        recompute()
        val refreshed = _state.value
        if (refreshed.errors.hasErrors) { _state.value = refreshed.copy(showValidation = true); return }
        _state.value = refreshed.copy(isSaving = true)
        viewModelScope.launch {
            val r = refreshed.liveResult
            val savedId = repo.saveSampleWithImages(
                existingSampleId = refreshed.editingSampleId, existingReportNo = refreshed.editingReportNo, existingCreatedAt = refreshed.editingCreatedAt,
                customerName = refreshed.customerName, customerPhone = refreshed.customerPhone, customerVillage = refreshed.customerVillage,
                sampleBuilder = { custId, reportNo, createdAt ->
                    SampleEntity(
                        id = refreshed.editingSampleId ?: 0L, reportNo = reportNo, customerId = custId,
                        ornamentType = refreshed.effectiveOrnamentType, description = refreshed.description.trim(), pieces = refreshed.pieces,
                        grossWeightG = refreshed.grossWeightStr.toDoubleOrNull() ?: 0.0,
                        sampleTakenG = refreshed.sampleTakenStr.toDoubleOrNull() ?: 0.0,
                        keptByLabG = refreshed.keptByLabStr.toDoubleOrNull() ?: 0.0,
                        testMode = refreshed.testMode.name,
                        beforeTestWeightG = if (refreshed.testMode == TestMode.WEIGHT_BASED) refreshed.beforeTestStr.toDoubleOrNull() ?: 0.0 else 0.0,
                        afterTestPureSilverG = if (refreshed.testMode == TestMode.WEIGHT_BASED) refreshed.afterTestStr.toDoubleOrNull() ?: 0.0 else 0.0,
                        purityPercent = r.purityPercent, fineSilverG = r.fineSilverG,
                        testingFee = refreshed.testingFeeStr.toDoubleOrNull() ?: 0.0,
                        amountPaid = refreshed.amountPaidStr.toDoubleOrNull() ?: 0.0,
                        paymentMode = refreshed.paymentMode.name, testedBy = refreshed.testedBy.trim(), notes = refreshed.notes.trim(), createdAt = createdAt
                    )
                },
                pendingImages = refreshed.images
            )
            _state.value = _state.value.copy(isSaving = false, savedSampleId = savedId)
        }
    }

    private fun recompute() {
        val st = _state.value
        val (errors, result) = Calculations.validateAndCompute(
            st.customerName, st.effectiveOrnamentType, st.pieces, st.grossWeightStr, st.sampleTakenStr, st.keptByLabStr,
            st.testMode, st.beforeTestStr, st.afterTestStr, st.directPurityStr, st.testingFeeStr, st.amountPaidStr, st.silverRatePerGram
        )
        _state.value = st.copy(errors = errors, liveResult = result)
    }

    private fun updateReferencePanel() {
        val st = _state.value
        val nameKey = st.customerName.trim().lowercase()
        val orn = st.effectiveOrnamentType.trim().lowercase()
        if (nameKey.length < 2 || orn.isEmpty()) { _referenceHint.value = null; return }
        _referenceHint.value = Calculations.buildReferenceHint(
            allSamplesCache.filter { it.customer.name.trim().lowercase() == nameKey && it.sample.ornamentType.trim().lowercase() == orn && it.id != st.editingSampleId }
        )
    }
}
