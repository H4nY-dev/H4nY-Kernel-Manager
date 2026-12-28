# H4nY Kernel API (HKAPI)

- Developer: H4nY_dev
- Projects: H4nY Kernel and H4nY Kernel Manager
- Status: APPROVED CONCEPT
- Implementation: PLANNED

## Objective

Provide a stable, versioned diagnostic interface
between H4nY Kernel and H4nY Kernel Manager.

Avoid requiring application updates for every
new kernel build.

## Planned information

- HKAPI interface version
- Kernel project version
- Release channel
- Build revision
- Target device
- Supported diagnostic capabilities
- Integration versions
- Supported performance controls

## Design requirements

- Read-only diagnostic interface.
- Explicit interface versioning.
- Backward compatibility where possible.
- Capability-based feature discovery.
- No assumptions based solely on kernel names.
- Unknown values must remain unknown.
- Preserve Android security boundaries.
- No automatic privileged operations.
- Graceful fallback when HKAPI is unavailable.

## Legacy kernel support

Existing kernels without HKAPI remain supported
through Android APIs and available read-only
diagnostic sources.

Kernel identity is parsed dynamically.

Historical build metadata is informational and
must not be treated as runtime verification.

## Compatibility states

- COMPATIBLE
- PARTIALLY_COMPATIBLE
- UNVERIFIED
- INCOMPATIBLE

Compatibility requires actual capability evidence.

A recognized kernel name is not sufficient proof
of compatibility or integration functionality.

## Development status

HKAPI is not implemented in the kernel.

The interface transport, schema and version
negotiation remain to be designed.

Kernel implementation requires a separate
development milestone and validation.
