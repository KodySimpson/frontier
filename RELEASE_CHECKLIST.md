# Frontier 1.0.0 Release Checklist

This file records the local release-candidate gate. GitHub Actions is considered verified only after its remote run is observed; local success is not a substitute for that evidence.

## Candidate identity

- Version: `1.0.0`
- Candidate artifact: `frontier-1.0.0.jar`
- Canonical source: green Ubuntu GitHub Actions validation artifact
- Canonical SHA-256: `e8f91e77505422d087f55886bbc293d2de70e2dc6fabef957765a74c1f366289`
- Reference Windows SHA-256: `fd007428c2633398f54319ad6b8ccd2c7d90f2e7e265cd3fb699dc04429e70c5`
- Required game: Minecraft Java 26.2
- Required loader: Fabric Loader 0.19.3 or newer
- Required dependency: Fabric API 0.157.0+26.2

The Windows and Ubuntu archives contain identical payloads for every one of their 159 non-manifest files. Their byte hashes differ only because Loom emits the semantically unordered `Fabric-Loom-Client-Only-Entries` manifest value in an operating-system-dependent order. The green Ubuntu validation artifact is therefore the canonical release candidate.

## Automated local gate

- [x] Pure JUnit tests pass.
- [x] Required server GameTests pass.
- [x] Automated production-client GameTest reaches a rendered world and exits cleanly.
- [x] Data generation is deterministic and a repeated run makes no tracked changes.
- [x] Clean build succeeds on Java 25.
- [x] Dedicated-server startup reaches the ready state without Frontier errors.
- [x] Final JAR contains the icon, metadata, common/client classes, mixin config, and generated resources.
- [x] Local and canonical CI JARs contain identical non-manifest payloads.

## Remote and human gates

- [ ] GitHub Actions validation job passes on the intended commit.
- [ ] GitHub Actions automated production-client smoke job passes on the intended commit.
- [x] Downloaded CI artifact hash matches the candidate identity above.
- [ ] Manual visual and gameplay checks are completed by the course author.
- [ ] README, changelog, credits, supported versions, and release notes are reviewed.
- [ ] The release is created from the intended commit and only the distributable JAR is attached.

No merge, tag, GitHub release, or artifact upload is performed by this checklist itself.
