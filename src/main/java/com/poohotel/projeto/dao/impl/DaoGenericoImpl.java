package com.poohotel.projeto.dao.impl;

import com.poohotel.projeto.annotation.Id;
import com.poohotel.projeto.dao.DaoGenerico;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class DaoGenericoImpl<V> implements DaoGenerico<V> {

    protected Map<Integer, V> map = new LinkedHashMap<>();
    private int contador = 0;

    @Override
    public Map<Integer, V> getMap() {
        return map;
    }

    @Override
    public void setMap(Map<Integer, V> map) {
        this.map = map;
    }

    @Override
    public int getContador() {
        return contador;
    }

    @Override
    public void setContador(int contador) {
        this.contador = contador;
    }

    @Override
    public V cadastrar(V obj) {
        Field[] fields = obj.getClass().getDeclaredFields();
        for (Field campo : fields) {
            if (campo.isAnnotationPresent(Id.class)) {
//              String metodoGet = "get" + campo.getName().substring(0,1).toUpperCase() +
//                     campo.getName().substring(1);
                String metodoSet = "set" + campo.getName().substring(0,1).toUpperCase() +
                    campo.getName().substring(1);
                try {
//                  Method methodGet = obj.getClass().getMethod(metodoGet);
                    Method methodSet = obj.getClass().getDeclaredMethod(metodoSet, int.class);
                    methodSet.setAccessible(true);
                    methodSet.invoke(obj, ++contador);
                    map.put(contador, obj);
                    return obj;
                } catch (NoSuchMethodException |
                         InvocationTargetException |
                         IllegalAccessException e) {
                    throw new RuntimeException(e);
                }
            }
        }
        throw new RuntimeException("Não achou método anotado com @Id");
    }

    @Override
    public Optional<V> remover(Integer numero) {
        return Optional.ofNullable(map.remove(numero));
    }

    // Assim, se o produto existir, o método retorna Optional.of(valor); 
    // caso contrário, retorna Optional.empty(). 
    // ofNullable é importante porque Optional.of(null) lança uma exceção.
    @Override
    public Optional<V> recuperar(Integer numero) {
        return Optional.ofNullable(map.get(numero));
    }

    @Override
    public List<V> recuperarTodos() {
        return map.values().stream().toList();
    }

    @Override
    public boolean vazio() {
        return map.isEmpty();
    }
}
