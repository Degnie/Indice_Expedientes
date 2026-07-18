# Changelog

## [Unreleased]

### Added
- Integración opcional con Oracle SQL: si `DB_URL`, `DB_USER` y `DB_PASSWORD` están definidas, la app persiste en Oracle en vez de memoria, sin cambiar el comportamiento por defecto.
- Búsqueda por nombre de archivo y detalle completo en el panel de auditoría.
- Concurrencia con `CopyOnWriteArrayList` y patrón Repository para desacoplar el acceso a datos.

### Fixed
- Borrado quirúrgico por `idRegistro` en el índice (antes el borrado con `CopyOnWriteArrayList` podía afectar registros equivocados).

### Changed
- Aclarado en el panel Eliminar que la acción borra el índice, no el contenido del expediente.
- Optimizada la búsqueda del índice invertido.

## Initial commit

Sistema CRUD de gestión de expedientes con índice invertido: capas de control, servicio, DAO y entidades, con interfaz web en `webapp/`.
