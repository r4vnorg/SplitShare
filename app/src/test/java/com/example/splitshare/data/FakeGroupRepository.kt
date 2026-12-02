package com.example.splitshare.data

import com.example.splitshare.domain.model.Expense
import com.example.splitshare.domain.model.Group
import com.example.splitshare.domain.model.GroupDetailData
import com.example.splitshare.domain.model.GroupInfo
import com.example.splitshare.domain.model.Participant
import com.example.splitshare.domain.model.ParticipantWithPerson
import com.example.splitshare.domain.model.SyncStatus
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine

/** In-memory test double for ViewModel tests; avoids needing a real Room database or network. */
class FakeGroupRepository : GroupRepository {

    val createdGroups = mutableListOf<Group>()

    /** (groupId, email) pairs, in the order they were added. */
    val addedParticipants = mutableListOf<Pair<String, String>>()
    val removedParticipants = mutableListOf<Pair<String, String>>()

    private val groupsFlow = MutableStateFlow<List<GroupInfo>>(emptyList())
    private val groupFlow = MutableStateFlow<Group?>(null)
    private val participantsFlow = MutableStateFlow<List<ParticipantWithPerson>>(emptyList())
    private val expensesFlow = MutableStateFlow<List<Expense>>(emptyList())

    fun emitGroups(groups: List<GroupInfo>) {
        groupsFlow.value = groups
    }

    fun emitGroup(group: Group?) {
        groupFlow.value = group
    }

    fun emitParticipants(participants: List<ParticipantWithPerson>) {
        participantsFlow.value = participants
    }

    /** Expenses shown by [observeDetailData] (Group Detail reads them through the group repository). */
    fun emitExpenses(expenses: List<Expense>) {
        expensesFlow.value = expenses
    }

    override fun observeGroups(): Flow<List<GroupInfo>> = groupsFlow

    override fun observeDetailData(groupId: String): Flow<GroupDetailData> =
        combine(groupFlow, participantsFlow, expensesFlow) { group, participants, expenses ->
            GroupDetailData(group, participants, expenses)
        }

    override fun observeParticipants(groupId: String): Flow<List<ParticipantWithPerson>> = participantsFlow

    override suspend fun createGroup(name: String, description: String) {
        createdGroups += Group(
            id = "group-${createdGroups.size}",
            name = name,
            description = description,
            createdAt = 0L,
            syncStatus = SyncStatus.PENDING,
        )
    }

    override suspend fun addParticipant(groupId: String, email: String) {
        addedParticipants += groupId to email
    }

    override suspend fun removeParticipant(groupId: String, personId: String) {
        removedParticipants += groupId to personId
    }

    override suspend fun getPendingCreatedGroups(): List<Group> = emptyList()

    override suspend fun getPendingParticipantAdditions(): List<ParticipantWithPerson> = emptyList()

    override suspend fun replaceTemporaryGroup(old: Group, new: GroupInfo) = Unit

    override suspend fun updateTemporaryParticipant(old: Participant, new: ParticipantWithPerson) = Unit

    override suspend fun setGroupSyncStatus(group: Group, status: SyncStatus) = Unit

    override suspend fun setParticipantSyncStatus(participant: Participant, status: SyncStatus) = Unit
}
