package com.k4.logitrack.service.impl;

import com.k4.logitrack.dto.request.BodegaRequestDto;
import com.k4.logitrack.dto.response.BodegaDestinoDto;
import com.k4.logitrack.dto.response.BodegaResponseDto;
import com.k4.logitrack.mapper.BodegaMapper;
import com.k4.logitrack.model.Bodega;
import com.k4.logitrack.model.Ciudad;
import com.k4.logitrack.model.Inventario;
import com.k4.logitrack.model.Usuario;
import com.k4.logitrack.model.enums.EstadoUsuario;
import com.k4.logitrack.model.enums.Rol;
import com.k4.logitrack.repository.BodegaRepository;
import com.k4.logitrack.repository.CiudadRepository;
import com.k4.logitrack.repository.InventarioRepository;
import com.k4.logitrack.repository.MovimientoRepository;
import com.k4.logitrack.repository.UsuarioRepository;
import com.k4.logitrack.security.AlcanceBodegas;
import com.k4.logitrack.security.UsuarioActual;
import com.k4.logitrack.service.BodegaService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

//Aqui estan las reglas de las bodegas
@Service
@RequiredArgsConstructor
public class BodegaServiceImpl implements BodegaService {

    private final BodegaRepository bodegaRepository;
    private final CiudadRepository ciudadRepository;
    private final UsuarioRepository usuarioRepository;
    private final InventarioRepository inventarioRepository;
    private final MovimientoRepository movimientoRepository;
    private final BodegaMapper bodegaMapper;
    private final UsuarioActual usuarioActual;
    private final AlcanceBodegas alcanceBodegas;

    //Crea la bodega revisando ciudad y encargado
    @Override
    @Transactional
    public BodegaResponseDto guardar(BodegaRequestDto dto) {
        if (bodegaRepository.existsByNombreIgnoreCase(dto.nombre().trim())) {
            throw new IllegalArgumentException("Ya existe una bodega llamada '" + dto.nombre().trim() + "'");
        }
        Ciudad ciudad = buscarCiudad(dto.ciudadId());
        Usuario encargado = buscarEncargado(dto.encargadoId(), ciudad);

        Bodega bodega = bodegaRepository.save(bodegaMapper.dtoToEntity(dto, ciudad, encargado));
        return bodegaMapper.entityToDto(bodega, 0L);
    }

    //Cambia la bodega revisando que los datos tengan sentido
    @Override
    @Transactional
    public BodegaResponseDto actualizar(BodegaRequestDto dto, Long id) {
        Bodega bodega = buscar(id);
        if (bodegaRepository.existsByNombreIgnoreCaseAndIdNot(dto.nombre().trim(), id)) {
            throw new IllegalArgumentException("Ya existe otra bodega llamada '" + dto.nombre().trim() + "'");
        }

        //La capacidad nueva no puede ser menor a lo que ya hay guardado
        Long ocupadas = inventarioRepository.sumarCantidadPorBodega(id);
        if (dto.capacidad() < ocupadas) {
            throw new IllegalArgumentException("La capacidad no puede ser menor a las " + ocupadas
                    + " unidades que la bodega tiene almacenadas");
        }

        Ciudad ciudad = buscarCiudad(dto.ciudadId());
        //Si se cambia de ciudad con productos adentro el inventario quedaria en la sede equivocada
        if (!ciudad.getId().equals(bodega.getCiudad().getId()) && ocupadas > 0) {
            throw new IllegalArgumentException("No se puede cambiar la ciudad de una bodega que tiene productos; "
                    + "primero transfiera su inventario");
        }
        Usuario encargado = buscarEncargado(dto.encargadoId(), ciudad);

        bodegaMapper.updateEntityFromDto(dto, bodega, ciudad, encargado);
        return bodegaMapper.entityToDto(bodegaRepository.save(bodega), ocupadas);
    }

    //Cada rol ve solo las bodegas de su alcance (ADMIN todas, EMPLEADO las suyas, ASESOR su sede)
    @Override
    @Transactional(readOnly = true)
    public List<BodegaResponseDto> listar(Long ciudadId) {
        List<Long> visibles = alcanceBodegas.idsVisibles(usuarioActual.obtener());
        List<Bodega> bodegas = ciudadId == null ? bodegaRepository.findAll() : bodegaRepository.findByCiudadId(ciudadId);

        return bodegas.stream()
                .filter(b -> visibles == null || visibles.contains(b.getId()))
                .map(b -> bodegaMapper.entityToDto(b, inventarioRepository.sumarCantidadPorBodega(b.getId())))
                .toList();
    }

    //Busca una bodega si el usuario la puede ver
    @Override
    @Transactional(readOnly = true)
    public BodegaResponseDto buscarId(Long id) {
        Bodega bodega = buscar(id);
        alcanceBodegas.validarAcceso(usuarioActual.obtener(), id);
        return bodegaMapper.entityToDto(bodega, inventarioRepository.sumarCantidadPorBodega(id));
    }

    //Todas las bodegas con datos minimos: destinos posibles de una transferencia
    @Override
    @Transactional(readOnly = true)
    public List<BodegaDestinoDto> listarDestinos() {
        return bodegaRepository.findAll().stream()
                .map(b -> new BodegaDestinoDto(b.getId(), b.getNombre(), b.getCiudad().getNombre()))
                .toList();
    }

    /**
     * Solo se elimina una bodega vacia y sin historial de movimientos.
     * Si tiene historial no se puede borrar porque se perderia la trazabilidad.
     */
    @Override
    @Transactional
    public void eliminar(Long id) {
        Bodega bodega = buscar(id);
        if (movimientoRepository.existsByBodegaOrigenIdOrBodegaDestinoId(id, id)) {
            throw new IllegalArgumentException("No se puede eliminar la bodega: tiene movimientos en su historial");
        }
        if (inventarioRepository.existsByBodegaIdAndCantidadGreaterThan(id, 0)) {
            throw new IllegalArgumentException("No se puede eliminar la bodega: todavia tiene productos almacenados");
        }
        //Registros de inventario en cero
        for (Inventario inventario : inventarioRepository.findByBodegaId(id)) {
            inventarioRepository.delete(inventario);
        }
        bodegaRepository.delete(bodega);
    }

    //Busca la bodega o avisa que no existe
    private Bodega buscar(Long id) {
        return bodegaRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("La bodega con id " + id + " no existe"));
    }

    //Busca la ciudad o avisa que no existe
    private Ciudad buscarCiudad(Long ciudadId) {
        return ciudadRepository.findById(ciudadId)
                .orElseThrow(() -> new EntityNotFoundException("La ciudad con id " + ciudadId + " no existe"));
    }

    //El encargado debe ser un EMPLEADO ACTIVO de la misma ciudad de la bodega
    private Usuario buscarEncargado(Long encargadoId, Ciudad ciudad) {
        if (encargadoId == null) return null;
        Usuario encargado = usuarioRepository.findById(encargadoId)
                .orElseThrow(() -> new EntityNotFoundException("El usuario encargado con id " + encargadoId + " no existe"));

        if (encargado.getRol() != Rol.EMPLEADO) {
            throw new IllegalArgumentException("El encargado debe tener rol EMPLEADO");
        }
        if (encargado.getEstado() != EstadoUsuario.ACTIVO) {
            throw new IllegalArgumentException("El encargado debe estar ACTIVO");
        }
        if (!encargado.getPersona().getCiudad().getId().equals(ciudad.getId())) {
            throw new IllegalArgumentException("El encargado debe pertenecer a la misma sede de la bodega ("
                    + ciudad.getNombre() + ")");
        }
        return encargado;
    }
}
