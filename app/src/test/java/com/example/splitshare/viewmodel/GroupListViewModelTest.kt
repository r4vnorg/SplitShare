package com.example.splitshare.viewmodel

import com.example.splitshare.data.FakeGroupRepository
import com.example.splitshare.domain.model.Group
import com.example.splitshare.domain.model.GroupInfo
import com.example.splitshare.domain.model.SyncStatus
import com.example.splitshare.data.participantWithPerson
import com.example.splitshare.domain.model.Person
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class GroupListViewModelTest {

    private fun groupInfo(id: String, name: String, memberCount: Int) = GroupInfo(
        group = Group(id, name, description = "", createdAt = 0L, syncStatus = SyncStatus.SYNCED),
        participants = (1..memberCount).map { participantWithPerson(Person("p$it", "P$it", "p$it@x.com", ""), id).participant },
    )

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun emptyRepositoryStartsWithNoGroups() {
        val viewModel = GroupListViewModel(FakeGroupRepository())

        assertTrue(viewModel.uiState.value.groups.isEmpty())
        assertFalse(viewModel.uiState.value.isLoading)
    }

    @Test
    fun uiStateReflectsRepositoryGroups() {
        val repository = FakeGroupRepository()
        repository.emitGroups(listOf(groupInfo("g1", "Cabin trip", 3)))

        val viewModel = GroupListViewModel(repository)

        assertEquals(listOf(groupInfo("g1", "Cabin trip", 3)), viewModel.uiState.value.groups)
    }

    @Test
    fun uiStateUpdatesWhenRepositoryEmitsAgain() {
        val repository = FakeGroupRepository()
        val viewModel = GroupListViewModel(repository)

        repository.emitGroups(listOf(groupInfo("g1", "Cabin trip", 1)))

        assertEquals(1, viewModel.uiState.value.groups.size)
    }
}
