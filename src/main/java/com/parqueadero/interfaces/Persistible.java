package com.parqueadero.interfaces;

import java.util.List;

public interface Persistible<T> {
    List<T> cargar();
    void guardar(List<T> items);
}
