package com.example.splitshare.viewmodel

import androidx.lifecycle.SavedStateHandle
import com.example.splitshare.data.FakeExpenseRepository
import com.example.splitshare.data.FakeGroupRepository
import com.example.splitshare.data.FakePersonRepository
import com.example.splitshare.domain.model.Expense
import com.example.splitshare.domain.model.ExpenseSplit
import com.example.splitshare.data.participantWithPerson
import com.example.splitshare.domain.model.Person
import com.example.splitshare.domain.model.SyncStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class ManageMembersViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val groupId = "g1"
    private val groupRepository = FakeGroupRepository()
    private val expenseRepository = FakeExpenseRepository()
    private val personRepository = FakePersonRepository()

    private fun viewModel() = ManageMembersViewModel(
        savedStateHandle = SavedStateHandle(mapOf("groupId" to groupId)),
        groupRepository = groupRepository,
        expenseRepository = expenseRepository,
        personRepository = personRepository,
    )

    @Test
    fun membersReflectActiveParticipants() {
        groupRepository.emitParticipants(
            listOf(participantWithPerson(Person("p1", "Alice", "alice@example.com", "")))
        )

        val viewModel = viewModel()

        assertEquals(1, viewModel.uiState.value.members.size)
        assertEquals("Alice", viewModel.uiState.value.members.single().name)
    }

    @Test
    fun removingAMemberWithZeroBalanceSucceeds() {
        groupRepository.emitParticipants(listOf(participantWithPerson(Person("p1", "Alice", "a@x.com", ""))))
        expenseRepository.emitExpenses(emptyList())

        val viewModel = viewModel()
        viewModel.removeParticipant("p1")

        assertEquals(listOf("g1" to "p1"), groupRepository.removedParticipants)
        assertNull(viewModel.uiState.value.removeError)
    }

    @Test
    fun removingAMemberWithNonZeroBalanceIsBlocked() {
        groupRepository.emitParticipants(listOf(participantWithPerson(Person("p1", "Alice", "a@x.com", ""))))
        expenseRepository.emitExpenses(
            listOf(
                Expense(
                    id = "e1",
                    groupId = groupId,
                    description = "Dinner",
                    amountMinor = 1000L,
                    payerId = "p1",
                    createdAt = 0L,
                    syncStatus = SyncStatus.PENDING,
                    splits = listOf(ExpenseSplit("p1", 500L), ExpenseSplit("p2", 500L)),
                )
            )
        )

        val viewModel = viewModel()
        viewModel.removeParticipant("p1")

        assertTrue(groupRepository.removedParticipants.isEmpty())
        assertEquals("Cannot remove: outstanding balance of 5,00 kr", viewModel.uiState.value.removeError)
    }

    @Test
    fun invalidEmailBlocksAddingAParticipant() {
        val viewModel = viewModel()
        viewModel.onNewPersonEmailChange("not-an-email")

        viewModel.addParticipant()

        assertEquals("Enter a valid email", viewModel.uiState.value.emailError)
        assertTrue(groupRepository.addedParticipants.isEmpty())
    }

    @Test
    fun changingTheEmailClearsItsError() {
        val viewModel = viewModel()
        viewModel.onNewPersonEmailChange("")
        viewModel.addParticipant()
        assertEquals("Email is required", viewModel.uiState.value.emailError)

        viewModel.onNewPersonEmailChange("bob@example.com")

        assertNull(viewModel.uiState.value.emailError)
    }

    @Test
    fun validEmailAddsParticipantToTheGroup() {
        val viewModel = viewModel()
        viewModel.onNewPersonEmailChange("bob@example.com")

        viewModel.addParticipant()

        assertEquals(listOf(groupId to "bob@example.com"), groupRepository.addedParticipants)
    }
}
