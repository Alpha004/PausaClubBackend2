package com.pausaclub.infra.adapters.out.repositories;

import com.pausaclub.domain.exceptions.MovimientoFinancieroAlreadyAnulado;
import com.pausaclub.domain.exceptions.MovimientoFinancieroNotFound;
import com.pausaclub.domain.models.FinancialMovement;
import com.pausaclub.domain.ports.out.MovimientoFinancieroRepositoryPort;
import com.pausaclub.infra.adapters.in.model.EstadoMovimiento;
import com.pausaclub.infra.adapters.out.mappers.MovimientoFinancieroMapper;
import com.pausaclub.infra.entities.mysql.MovimientoFinancieroEntity;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import java.time.LocalDateTime;
import java.util.Optional;

import static com.pausaclub.shared.constants.ConstantsParams.USUARIO_SISTEMA;

@ApplicationScoped
@RequiredArgsConstructor
@Slf4j
public class MovimientoFinancieroAdapter implements MovimientoFinancieroRepositoryPort {

    private final MovimientoFinancieroRepository movimientoFinancieroRepository;
    private final MovimientoFinancieroMapper movimientoFinancieroMapper;

    @Override
    @Transactional
    public FinancialMovement guardar(FinancialMovement movimiento) {
        MovimientoFinancieroEntity entity = movimientoFinancieroMapper.toEntity(movimiento);
        entity.setFechaCreacion(LocalDateTime.now());
        entity.setUsuarioCreacion(USUARIO_SISTEMA);
        this.movimientoFinancieroRepository.persist(entity);
        return movimientoFinancieroMapper.toDomain(entity);
    }

    @Override
    @Transactional
    public FinancialMovement actualizarPorId(Long id, FinancialMovement movimiento) {
        MovimientoFinancieroEntity entity = this.movimientoFinancieroRepository.findByIdOptional(id)
                .orElseThrow(() -> new MovimientoFinancieroNotFound("Movimiento Financiero no encontrado con el id: " + id.toString()));
        entity.setId(id);
        entity.setTipoMovimiento(movimiento.getTipoMovimiento());
        entity.setCategoria(movimiento.getCategoria());
        entity.setMonto(movimiento.getMonto());
        entity.setDescripcion(movimiento.getDescripcion());
        entity.setFechaMovimiento(movimiento.getFechaMovimiento());
        entity.setUsuarioActualizacion(USUARIO_SISTEMA);
        entity.setFechaActualizacion(LocalDateTime.now());
        entity.setVersionRegistro(entity.getVersionRegistro()+1);
        this.movimientoFinancieroRepository.persist(entity);
        return movimientoFinancieroMapper.toDomain(entity);
    }

    @Override
    public Optional<FinancialMovement> findById(Long id) {
        return this.movimientoFinancieroRepository.findByIdOptional(id)
                .map(movimientoFinancieroMapper::toDomain);
    }

    @Override
    @Transactional
    public void anular(Long id) {
        this.movimientoFinancieroRepository.findByIdOptional(id)
                .map(ent -> {
                    if (ent.getEstado() == EstadoMovimiento.ANULADO) {
                        throw new MovimientoFinancieroAlreadyAnulado(
                                "Movimiento Financiero ya anulado con el id: " + id);
                    }
                    ent.setId(id);
                    ent.setEstado(EstadoMovimiento.ANULADO);
                    ent.setUsuarioAnulacion(USUARIO_SISTEMA);
                    ent.setFechaAnulacion(LocalDateTime.now());
                    ent.setVersionRegistro(ent.getVersionRegistro()+1);
                    this.movimientoFinancieroRepository.persist(ent);
                    log.info("Movimiento financiero anulado con id: {}", id);
                    return ent;
                })
                .orElseThrow(() -> new MovimientoFinancieroNotFound(
                        "Movimiento Financiero no encontrado con el id: " + id));
    }
}
