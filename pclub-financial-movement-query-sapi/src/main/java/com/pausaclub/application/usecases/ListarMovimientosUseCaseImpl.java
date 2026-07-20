package com.pausaclub.application.usecases;

import com.pausaclub.domain.models.MovimientoRead;
import com.pausaclub.domain.models.MovimientoReadPage;
import com.pausaclub.domain.ports.in.ListarMovimientosUseCase;
import com.pausaclub.domain.ports.out.MovimientoReadPort;
import io.smallrye.mutiny.Uni;
import jakarta.enterprise.context.ApplicationScoped;
import lombok.RequiredArgsConstructor;

import java.util.List;

@ApplicationScoped
@RequiredArgsConstructor
public class ListarMovimientosUseCaseImpl implements ListarMovimientosUseCase {

    private final MovimientoReadPort movimientoReadPort;

    @Override
    public Uni<MovimientoReadPage> listar(String tipoMovimiento, String categoria,
                                          String estado, int page, int size) {
        int offset = page * size;

        Uni<List<MovimientoRead>> contenido = movimientoReadPort
                .listar(tipoMovimiento, categoria, estado, offset, size)
                .collect().asList();

        Uni<Long> total = movimientoReadPort.contar(tipoMovimiento, categoria, estado);

        return Uni.combine().all().unis(contenido, total)
                .asTuple()
                .onItem().transform(tuple -> {
                    List<MovimientoRead> items = tuple.getItem1();
                    long totalElements = tuple.getItem2();
                    int totalPages = (int) Math.ceil((double) totalElements / size);

                    return MovimientoReadPage.builder()
                            .content(items)
                            .totalElements(totalElements)
                            .totalPages(totalPages)
                            .currentPage(page)
                            .size(size)
                            .build();
                });
    }
}
