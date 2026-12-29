package com.chandilab.app.ui.viewmodel

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.chandilab.app.AppContainer
import com.chandilab.app.data.db.CustomerEntity
import com.chandilab.app.data.db.DaybookEntity
import com.chandilab.app.data.db.ExpenseEntity
import com.chandilab.app.data.db.SampleImageEntity
import com.chandilab.app.data.db.SavedViewEntity
import com.chandilab.app.domain.AppSettings
import com.chandilab.app.domain.Calculations
import com.chandilab.app.domain.CustomerSummary
import com.chandilab.app.domain.DailyBucket
import com.chandilab.app.domain.DateRange
import com.chandilab.app.domain.DueCustomerGroup
import com.chandilab.app.domain.Formatters
import com.chandilab.app.domain.MonthlyBucket
import com.chandilab.app.domain.OrnamentStat
import com.chandilab.app.domain.PaymentStatus
import com.chandilab.app.domain.PeriodStats
import com.chandilab.app.domain.PeriodType
import com.chandilab.app.domain.PurityBand
import com.chandilab.app.domain.RegisterRow
import com.chandilab.app.domain.SampleFilter
import com.chandilab.app.domain.SampleItem
import com.chandilab.app.domain.SortOption
import com.chandilab.app.domain.UndoEvent
import com.chandilab.app.util.ContactsHelper
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.File
import java.util.Calendar

class SimpleViewModelFactory<T : ViewModel>(private val creator: () -> T) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <VM : ViewModel> create(modelClass: Class<VM>): VM = creator() as VM
}

class MainViewModel(val container: AppContainer) : ViewModel() {
    private val repo = container.repository

    val settings: StateFlow<AppSettings> = repo.settingsFlow.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AppSettings())
    val customers: StateFlow<List<CustomerEntity>> = repo.customersFlow.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val allSamples: StateFlow<List<SampleItem>> = repo.sampleItemsFlow.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val expenses: StateFlow<List<ExpenseEntity>> = repo.expensesFlow.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val daybooks: StateFlow<List<DaybookEntity>> = repo.daybooksFlow.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val savedViews: StateFlow<List<SavedViewEntity>> = repo.savedViewsFlow.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _recordsFilter = MutableStateFlow(SampleFilter())
    val recordsFilter: StateFlow<SampleFilter> = _recordsFilter.asStateFlow()

    private val _businessPeriod = MutableStateFlow(PeriodType.THIS_MONTH)
    val businessPeriod: StateFlow<PeriodType> = _businessPeriod.asStateFlow()

    private val _customStartMillis = MutableStateFlow<Long?>(null)
    private val _customEndMillis = MutableStateFlow<Long?>(null)

    val activeDateRange: StateFlow<DateRange> = combine(
        _businessPeriod, _customStartMillis, _customEndMillis
    ) { period, start, end ->
        Formatters.periodRange(period, start, end)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), Formatters.periodRange(PeriodType.THIS_MONTH))

    private val _toastMessage = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val toastMessage = _toastMessage.asSharedFlow()

    private val _undoEvent = MutableSharedFlow<UndoEvent>(extraBufferCapacity = 4)
    val undoEvent = _undoEvent.asSharedFlow()

    val filteredSamples: StateFlow<List<SampleItem>> = combine(allSamples, _recordsFilter) { list, filter ->
        applyFilter(list, filter)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val customerSummaries: StateFlow<List<CustomerSummary>> = combine(customers, allSamples) { custs, samples ->
        val byCust = samples.groupBy { it.customer.id }
        custs.map { c ->
            val list = byCust[c.id].orEmpty()
            val mostCommon = list
                .map { it.sample.ornamentType.trim() }
                .filter { it.isNotEmpty() }
                .groupBy { it.lowercase() }
                .maxByOrNull { it.value.size }?.value?.firstOrNull() ?: "—"
            CustomerSummary(
                customer = c, sampleCount = list.size,
                totalFineSilverG = list.sumOf { it.sample.fineSilverG },
                totalRevenue = list.sumOf { it.sampleRevenue },
                totalFeesBilled = list.sumOf { it.sample.testingFee },
                totalDues = list.sumOf { it.amountDue },
                avgPurity = Calculations.weightedAvgPurity(list),
                mostCommonOrnament = mostCommon,
                firstVisitMillis = list.minOfOrNull { it.sample.createdAt },
                lastVisitMillis = list.maxOfOrNull { it.sample.createdAt }
            )
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val dueGroups: StateFlow<List<DueCustomerGroup>> = allSamples.combine(customers) { samples, _ ->
        val now = System.currentTimeMillis()
        samples.filter { it.amountDue > 0.001 }
            .groupBy { it.customer.id }
            .map { (_, list) ->
                val oldest = list.minOf { it.sample.createdAt }
                val days = Formatters.daysAgo(oldest, now)
                DueCustomerGroup(list.first().customer, list.sortedBy { it.sample.createdAt }, list.sumOf { it.amountDue }, days, Calculations.computeAgeingBucket(days))
            }.sortedByDescending { it.totalDue }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun updateFilter(transform: (SampleFilter) -> SampleFilter) { _recordsFilter.value = transform(_recordsFilter.value) }
    fun resetFilter() { _recordsFilter.value = SampleFilter() }

    fun applySavedView(view: SavedViewEntity) {
        _recordsFilter.value = SampleFilter(
            query = view.query, customerId = view.customerId, ornamentType = view.ornamentType,
            dateStartMillis = view.dateStartMillis, dateEndMillis = view.dateEndMillis,
            purityBand = view.purityBand?.let { n -> PurityBand.entries.firstOrNull { it.name == n } },
            paymentStatus = view.paymentStatus?.let { n -> PaymentStatus.entries.firstOrNull { it.name == n } },
            sort = SortOption.entries.firstOrNull { it.name == view.sortOption } ?: SortOption.NEWEST
        )
    }

    fun saveCurrentFilterView(name: String) {
        val f = _recordsFilter.value
        if (name.isBlank()) return
        viewModelScope.launch {
            repo.saveView(SavedViewEntity(name = name.trim(), query = f.query, customerId = f.customerId, ornamentType = f.ornamentType, dateStartMillis = f.dateStartMillis, dateEndMillis = f.dateEndMillis, purityBand = f.purityBand?.name, paymentStatus = f.paymentStatus?.name, sortOption = f.sort.name))
            _toastMessage.tryEmit("Saved view \"$name\"")
        }
    }

    fun setBusinessPeriod(type: PeriodType, customStart: Long? = null, customEnd: Long? = null) {
        _businessPeriod.value = type
        if (type == PeriodType.CUSTOM) { _customStartMillis.value = customStart; _customEndMillis.value = customEnd }
    }

    fun computePeriodStatsFor(range: DateRange): Pair<PeriodStats, PeriodStats?> {
        val all = allSamples.value; val exps = expenses.value; val rate = settings.value.silverRatePerGram
        val curr = Calculations.computePeriodStats(
            all.filter { it.sample.createdAt in range.startMillis..range.endMillis },
            all.filter { it.sample.createdAt < range.startMillis },
            exps.filter { it.dateMillis in range.startMillis..range.endMillis },
            rate
        )
        val prev = Formatters.previousEqualRange(range, _businessPeriod.value)?.let { pr ->
            Calculations.computePeriodStats(
                all.filter { it.sample.createdAt in pr.startMillis..pr.endMillis },
                all.filter { it.sample.createdAt < pr.startMillis },
                exps.filter { it.dateMillis in pr.startMillis..pr.endMillis },
                rate
            )
        }
        return curr to prev
    }

    fun computeLast14DaysSparkline(): List<Int> {
        val all = allSamples.value
        return (13 downTo 0).map { d ->
            val cal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -d) }
            val ts = cal.timeInMillis
            all.count { it.sample.createdAt in Formatters.startOfDay(ts)..Formatters.endOfDay(ts) }
        }
    }

    fun computeLast30DayBuckets(): List<DailyBucket> {
        val all = allSamples.value; val exps = expenses.value
        return (29 downTo 0).map { back ->
            val cal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -back) }
            val ts = cal.timeInMillis
            val s = Formatters.startOfDay(ts); val e = Formatters.endOfDay(ts)
            val ds = all.filter { it.sample.createdAt in s..e }
            DailyBucket(Formatters.dayKey(ts), Formatters.dateShort(ts), s, e, ds.size, ds.sumOf { it.sample.grossWeightG }, ds.sumOf { it.sample.fineSilverG }, ds.sumOf { it.sample.amountPaid }, ds.sumOf { it.sample.testingFee }, ds.sumOf { it.retainedSilverValue }, exps.filter { it.dateMillis in s..e }.sumOf { it.amount }, ds.sumOf { it.amountDue })
        }
    }

    fun computeLast12MonthBuckets(): List<MonthlyBucket> {
        val all = allSamples.value; val exps = expenses.value
        return (11 downTo 0).map { back ->
            val cal = Calendar.getInstance().apply { add(Calendar.MONTH, -back); set(Calendar.DAY_OF_MONTH, 1) }
            val s = Formatters.startOfDay(cal.timeInMillis)
            cal.set(Calendar.DAY_OF_MONTH, cal.getActualMaximum(Calendar.DAY_OF_MONTH))
            val e = Formatters.endOfDay(cal.timeInMillis)
            val ms = all.filter { it.sample.createdAt in s..e }
            MonthlyBucket(Formatters.monthKey(s), Formatters.monthLabel(s), s, e, ms.size, ms.sumOf { it.sample.grossWeightG }, ms.sumOf { it.sample.fineSilverG }, ms.sumOf { it.sample.amountPaid }, ms.sumOf { it.sample.testingFee }, ms.sumOf { it.retainedSilverValue }, exps.filter { it.dateMillis in s..e }.sumOf { it.amount }, ms.sumOf { it.amountDue })
        }
    }

    fun computeRegisterRows(range: DateRange, byMonth: Boolean): List<RegisterRow> {
        val samples = allSamples.value.filter { it.sample.createdAt in range.startMillis..range.endMillis }
        val exps = expenses.value.filter { it.dateMillis in range.startMillis..range.endMillis }
        val sGroups = samples.groupBy { if (byMonth) Formatters.monthKey(it.sample.createdAt) else Formatters.dayKey(it.sample.createdAt) }
        val eGroups = exps.groupBy { if (byMonth) Formatters.monthKey(it.dateMillis) else Formatters.dayKey(it.dateMillis) }
        return (sGroups.keys + eGroups.keys).sortedDescending().map { key ->
            val ss = sGroups[key].orEmpty(); val ee = eGroups[key].orEmpty()
            val expSum = ee.sumOf { it.amount }; val feesBilled = ss.sumOf { it.sample.testingFee }
            val retained = ss.sumOf { it.retainedSilverValue }
            val refMillis = ss.firstOrNull()?.sample?.createdAt ?: ee.firstOrNull()?.dateMillis ?: System.currentTimeMillis()
            val (start, end, label) = if (byMonth) {
                val cal = Calendar.getInstance().apply { timeInMillis = refMillis; set(Calendar.DAY_OF_MONTH, 1) }
                val s = Formatters.startOfDay(cal.timeInMillis)
                cal.set(Calendar.DAY_OF_MONTH, cal.getActualMaximum(Calendar.DAY_OF_MONTH))
                Triple(s, Formatters.endOfDay(cal.timeInMillis), Formatters.monthLabel(s))
            } else Triple(Formatters.startOfDay(refMillis), Formatters.endOfDay(refMillis), Formatters.date(refMillis))
            RegisterRow(key, label, start, end, ss.size, ss.sumOf { it.sample.grossWeightG }, ss.sumOf { it.sample.fineSilverG }, ss.sumOf { it.sample.amountPaid }, retained, expSum, feesBilled + retained - expSum, ss.sumOf { it.amountDue })
        }
    }

    fun computeHeatmap(samples: List<SampleItem>): Array<IntArray> {
        val mat = Array(7) { IntArray(6) }; val cal = Calendar.getInstance()
        samples.forEach { item ->
            cal.timeInMillis = item.sample.createdAt
            val dow = when (cal.get(Calendar.DAY_OF_WEEK)) {
                Calendar.MONDAY -> 0; Calendar.TUESDAY -> 1; Calendar.WEDNESDAY -> 2
                Calendar.THURSDAY -> 3; Calendar.FRIDAY -> 4; Calendar.SATURDAY -> 5; else -> 6
            }
            val hr = cal.get(Calendar.HOUR_OF_DAY)
            val slot = when { hr < 9 -> 0; hr < 12 -> 1; hr < 15 -> 2; hr < 18 -> 3; hr < 21 -> 4; else -> 5 }
            mat[dow][slot]++
        }
        return mat
    }

    fun computeOrnamentStats(samples: List<SampleItem>): List<OrnamentStat> =
        samples.groupBy { it.sample.ornamentType.trim().lowercase() }
            .filter { it.key.isNotEmpty() }
            .map { (_, list) ->
                val displayLabel = list.groupingBy { it.sample.ornamentType.trim() }
                    .eachCount()
                    .maxByOrNull { it.value }?.key ?: list.first().sample.ornamentType.trim()
                OrnamentStat(displayLabel, list.size, Calculations.weightedAvgPurity(list), list.sumOf { it.sample.fineSilverG })
            }
            .sortedByDescending { it.count }

    fun markSamplesPaid(ids: List<Long>) {
        viewModelScope.launch { repo.markSamplesPaid(ids); _toastMessage.tryEmit("Marked ${ids.size} sample(s) as paid") }
    }

    fun deleteSamples(ids: List<Long>) {
        if (ids.isEmpty()) return
        viewModelScope.launch {
            val (backupS, backupI) = repo.deleteSamplesWithBackup(ids)
            _undoEvent.tryEmit(UndoEvent("Deleted ${ids.size} sample(s)") { repo.restoreSamples(backupS, backupI) })
        }
    }

    fun addPhotoToSample(
        sampleId: Long,
        uri: Uri,
        isCertificate: Boolean = false,
        onSaved: ((String) -> Unit)? = null
    ) {
        viewModelScope.launch {
            val path = container.imageStorage.compressAndSaveFromUri(uri)
            if (path != null) {
                repo.addImageToSample(sampleId, path, isCertificate = isCertificate)
                _toastMessage.tryEmit(if (isCertificate) "Certificate saved" else "Photo added")
                onSaved?.invoke(path)
            } else {
                _toastMessage.tryEmit("Could not load photo")
            }
        }
    }

    fun addCameraPhotoToSample(
        sampleId: Long,
        file: File,
        isCertificate: Boolean = false,
        onSaved: ((String) -> Unit)? = null
    ) {
        viewModelScope.launch {
            val path = container.imageStorage.compressAndSaveFromUri(Uri.fromFile(file))
            file.delete()
            if (path != null) {
                repo.addImageToSample(sampleId, path, isCertificate = isCertificate)
                _toastMessage.tryEmit(if (isCertificate) "Certificate saved" else "Photo captured")
                onSaved?.invoke(path)
            } else {
                _toastMessage.tryEmit("Could not save photo")
            }
        }
    }

    fun importAllContacts(context: Context) {
        viewModelScope.launch {
            val contacts = ContactsHelper.readAllDeviceContacts(context)
            if (contacts.isEmpty()) {
                _toastMessage.tryEmit("No contacts found across phone, SIM or Gmail accounts")
                return@launch
            }
            val added = repo.importContacts(contacts.map { it.name to it.phone })
            _toastMessage.tryEmit(
                if (added > 0) "Copied $added contact(s) from all phone & Gmail accounts (read-only)"
                else "All contacts across phone & Gmail accounts are already synced"
            )
        }
    }

    fun setCoverImage(sampleId: Long, imageId: Long) { viewModelScope.launch { repo.setCoverImage(sampleId, imageId); _toastMessage.tryEmit("Cover photo updated") } }
    fun updateImageCaption(imageId: Long, caption: String) { viewModelScope.launch { repo.updateImageCaption(imageId, caption) } }
    fun deleteImage(image: SampleImageEntity) { viewModelScope.launch { repo.deleteImage(image); _toastMessage.tryEmit("Photo removed") } }
    fun updateCustomer(customer: CustomerEntity) { viewModelScope.launch { repo.updateCustomer(customer); _toastMessage.tryEmit("Customer updated") } }

    fun deleteCustomer(customer: CustomerEntity, onDeleted: () -> Unit) {
        viewModelScope.launch {
            val (c, s, i) = repo.deleteCustomerWithBackup(customer); onDeleted()
            _undoEvent.tryEmit(UndoEvent("Deleted ${c.name}") { repo.restoreCustomerBundle(c, s, i) })
        }
    }

    fun upsertExpense(expense: ExpenseEntity) { viewModelScope.launch { repo.upsertExpense(expense); _toastMessage.tryEmit("Expense saved") } }
    fun deleteExpense(expense: ExpenseEntity) {
        viewModelScope.launch {
            repo.deleteExpense(expense)
            _undoEvent.tryEmit(UndoEvent("Deleted expense") { repo.upsertExpense(expense) })
        }
    }

    fun upsertDaybook(daybook: DaybookEntity) { viewModelScope.launch { repo.upsertDaybook(daybook); _toastMessage.tryEmit(if (daybook.isClosed) "Daybook closed" else "Daybook updated") } }
    fun clearAllDemoData() { viewModelScope.launch { repo.clearAllData(); _toastMessage.tryEmit("All data cleared") } }
    fun emitToast(msg: String) { _toastMessage.tryEmit(msg) }

    suspend fun generateOfficialCertificatePdf(item: SampleItem): File {
        val certNo = repo.ensureCertificateNo(item.id)
        val updatedItem = item.copy(
            sample = item.sample.copy(certificateNo = certNo, certificateRequested = true)
        )
        return container.pdfGenerator.generateOfficialCertificate(updatedItem, settings.value, certNo)
    }

    fun updateSampleCertificateNo(sampleId: Long, certNo: Int) {
        if (certNo !in 1000..9999) {
            _toastMessage.tryEmit("Certificate No. must be between 1000 and 9999")
            return
        }
        viewModelScope.launch {
            repo.updateCertificateNo(sampleId, certNo)
            _toastMessage.tryEmit("Certificate No. updated to $certNo")
        }
    }

    private fun applyFilter(list: List<SampleItem>, f: SampleFilter): List<SampleItem> {
        val q = f.query.trim().lowercase()
        val filtered = list.filter { item ->
            val matchQ = q.isEmpty() || item.customer.name.lowercase().contains(q) || item.customer.phone.lowercase().contains(q) ||
                item.customer.village.lowercase().contains(q) || item.sample.reportNo.lowercase().contains(q) ||
                item.sample.ornamentType.lowercase().contains(q) || item.sample.description.lowercase().contains(q)
            matchQ && (f.customerId == null || item.customer.id == f.customerId) &&
                (f.ornamentType == null || item.sample.ornamentType.trim().equals(f.ornamentType.trim(), ignoreCase = true)) &&
                (f.dateStartMillis == null || item.sample.createdAt >= Formatters.startOfDay(f.dateStartMillis)) &&
                (f.dateEndMillis == null || item.sample.createdAt <= Formatters.endOfDay(f.dateEndMillis)) &&
                (f.purityBand == null || item.purityBand == f.purityBand) &&
                (f.paymentStatus == null || item.paymentStatus == f.paymentStatus) &&
                (!f.certificateOnly || item.sample.certificateRequested)
        }
        return when (f.sort) {
            SortOption.NEWEST -> filtered.sortedByDescending { it.sample.createdAt }
            SortOption.OLDEST -> filtered.sortedBy { it.sample.createdAt }
            SortOption.PURITY_HIGH -> filtered.sortedByDescending { it.sample.purityPercent }
            SortOption.PURITY_LOW -> filtered.sortedBy { it.sample.purityPercent }
            SortOption.WEIGHT_HIGH -> filtered.sortedByDescending { it.sample.grossWeightG }
            SortOption.FEE_HIGH -> filtered.sortedByDescending { it.sample.testingFee }
        }
    }
}
