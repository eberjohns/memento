# ADR-0004: Laptop is the hub; star topology (later)

Status: accepted

## Context
Two devices, one user; peer-to-peer adds complexity without benefit; heavy processing belongs on the laptop.

## Decision
The laptop database is canonical; the phone syncs only with it; both work alone. Built in slices 9 to 11.

## Consequences
Single ordering (`server_seq`) and simple conflicts. Phone-to-phone sync unsupported.

## Alternatives considered
Peer-to-peer with CRDTs; cloud relay.
