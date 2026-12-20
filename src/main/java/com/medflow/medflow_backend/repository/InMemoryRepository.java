package com.medflow.medflow_backend.repository;

import com.medflow.medflow_backend.exception.EntityNotFoundException;
import com.medflow.medflow_backend.model.Identifiable;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public class InMemoryRepository<T extends Identifiable<ID>, ID>{
    protected ConcurrentHashMap<ID, T> storage = new ConcurrentHashMap<>();
    public void save(T entity){
        storage.put(entity.getId(), entity);
    }
    public Optional<T> findById(ID id) {
        return Optional.ofNullable(storage.get(id));
    }
    public List<T> findAll(){
        return List.copyOf(storage.values());
    }

    public boolean existsById(ID id){
        return storage.containsKey(id);
    }

    public void deleteById(ID id){
        storage.remove(id);
    }
}
