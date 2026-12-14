package com.k4.logitrack.dto.request;

import com.k4.logitrack.model.enums.Rol;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

//Datos del formulario de registro
@Schema(description = "Formulario de registro: la cuenta queda PENDIENTE hasta que un asesor la apruebe")
public record RegistroRequestDto(
        @Schema(example = "1098765432")
        @NotBlank(message = "El documento es obligatorio")
        @Size(min = 5, max = 20, message = "El documento debe tener entre 5 y 20 caracteres")
        String documento,

        @Schema(example = "Pedro")
        @NotBlank(message = "El nombre es obligatorio")
        @Size(min = 2, max = 60, message = "El nombre debe tener entre 2 y 60 caracteres")
        String nombre,

        @Schema(example = "Martinez")
        @NotBlank(message = "El apellido es obligatorio")
        @Size(min = 2, max = 60, message = "El apellido debe tener entre 2 y 60 caracteres")
        String apellido,

        @Schema(example = "Calle 9 # 12-30")
        @NotBlank(message = "La direccion es obligatoria")
        @Size(max = 120, message = "La direccion no puede superar 120 caracteres")
        String direccion,

        @Schema(example = "pedro@gmail.com")
        @NotBlank(message = "El correo es obligatorio")
        @Email(message = "El correo no tiene un formato valido")
        @Size(max = 120, message = "El correo no puede superar 120 caracteres")
        String correo,

        @Schema(example = "3001234567")
        @Size(max = 20, message = "El telefono no puede superar 20 caracteres")
        String telefono,

        @Schema(description = "Ciudad (sede) donde trabajara", example = "1")
        @NotNull(message = "La ciudad es obligatoria")
        @Positive(message = "La ciudad debe ser un id valido")
        Long ciudadId,

        @Schema(example = "pmartinez")
        @NotBlank(message = "El usuario es obligatorio")
        @Size(min = 4, max = 40, message = "El usuario debe tener entre 4 y 40 caracteres")
        String username,

        @Schema(example = "1234")
        @NotBlank(message = "La contrasena es obligatoria")
        @Size(min = 4, max = 60, message = "La contrasena debe tener entre 4 y 60 caracteres")
        String password,

        @Schema(description = "Rol solicitado", example = "EMPLEADO")
        @NotNull(message = "El rol es obligatorio (ADMIN, ASESOR o EMPLEADO)")
        Rol rol
) {
}
