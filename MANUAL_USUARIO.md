# Manual de usuario – LogiTrack

## 1. Entrar al sistema
1. Abrir el frontend (`index.html`, con Live Server de VS Code).
2. Escribir usuario y contraseña y pulsar **Ingresar**.
3. Mensajes posibles:
   - *Usuario o contraseña incorrectos*: revise los datos.
   - *Cuenta PENDIENTE*: un asesor todavía no aprueba su registro.
   - *Cuenta INACTIVA*: fue desactivada o pasaron más de 120 días sin entrar. Hable con un asesor.

## 2. Registrarse
1. Pestaña **Registrarse**.
2. Llenar nombre, apellido, documento, dirección, correo, ciudad (sede), rol solicitado, usuario y contraseña.
3. Pulsar **Registrarme**. La cuenta queda **PENDIENTE** hasta que un asesor la acepte.

## 3. Dashboard
- Muestra, en tiempo real (se actualiza cada 10 segundos): valor del inventario, unidades, ocupación,
  movimientos de hoy, productos con stock bajo y solicitudes pendientes.
- Gráficas de movimientos de los últimos 7 días y unidades por tipo.
- Tablas de stock por bodega, productos más movidos, últimos movimientos y stock bajo.
- El administrador puede filtrar por ciudad. El botón **Pausar** detiene la actualización automática.
- Cada usuario ve solo su alcance: el empleado sus bodegas, el asesor su sede y el administrador todo.

## 4. Inventario
- Filtrar por ciudad (administrador) o por bodega, o marcar **Solo stock bajo**.
- Abajo se listan las bodegas con su ubicación, encargado y ocupación.

## 5. Movimientos (administrador y empleado)
1. Elegir el tipo:
   - **ENTRADA**: llegan productos a una bodega (suma).
   - **SALIDA**: salen productos de una bodega (resta).
   - **TRANSFERENCIA**: pasan de una bodega a otra, incluso de otra ciudad (resta y suma).
2. Elegir las bodegas, agregar los productos y la cantidad. Debajo de cada producto se ve
   **cuánto hay** en la bodega antes de registrar.
3. Pulsar **Registrar**. El mensaje muestra cómo quedó el stock (antes → después).
4. Si no hay stock suficiente o la bodega no tiene espacio, el sistema lo indica y no guarda nada.
5. En **Historial** se filtran los movimientos por tipo, ciudad y rango de fechas.

## 6. Usuarios (asesor y administrador)
- Por defecto se ven las solicitudes **pendientes**. El selector permite ver activos, inactivos o todos.
- **✓ Aceptar**: la cuenta queda ACTIVA.
- **✕ Denegar**: se elimina la solicitud.
- **Inactivar (despido)**: la persona ya no puede entrar.
- **Reactivar**: vuelve a quedar ACTIVA.
- El asesor solo gestiona empleados de su sede. Las cuentas de asesor y administrador las gestiona un administrador.

## 7. Auditoría (administrador)
- Resumen de cuántos INSERT, UPDATE y DELETE hay y el usuario más activo.
- Filtros por usuario, operación, entidad (Producto, Bodega, Usuario...) y fechas.
- La columna **Cambios** muestra en rojo el valor anterior y en verde el nuevo, solo de los campos que cambiaron.

## 8. Cerrar sesión
Botón **Cerrar sesión** en el menú. Por seguridad la sesión también termina sola a las 2 horas.
