package co.edu.uts.vestigia.subastas.repositorio;

import co.edu.uts.vestigia.subastas.modelo.ResultadoPuja;

public interface PujaRepositorioPersonalizado {
    ResultadoPuja registrarPuja(Long subastaId, Long compradorId, Long monto);
}
