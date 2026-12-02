package com.example.splitshare.data

import com.example.splitshare.domain.model.Participant
import com.example.splitshare.domain.model.ParticipantWithPerson
import com.example.splitshare.domain.model.Person
import com.example.splitshare.domain.model.SyncStatus

/** Test helper: an active participant of group "g1" (not removed, already synced). */
fun participantWithPerson(person: Person, groupId: String = "g1") = ParticipantWithPerson(
    participant = Participant(groupId = groupId, personId = person.id, addedAt = 0L, syncStatus = SyncStatus.SYNCED),
    person = person,
)
