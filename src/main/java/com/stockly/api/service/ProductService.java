package com.stockly.api.service;

import com.stockly.api.dto.ProductRequest;
import com.stockly.api.dto.ProductUpdateRequest;
import com.stockly.api.model.Product;
import com.stockly.api.repository.ProductRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class ProductService {
    private final ProductRepository repository;

    public ProductService(ProductRepository repository) {
        this.repository = repository;
    }

    public List<Product> findAll(String name) {
        if (name == null || name.isBlank()) {
            return repository.findAll();
        }
        return repository.findByNameContainingIgnoreCase(name.trim());
    }

    public Product findById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Produto não encontrado"));
    }

    public Product create(ProductRequest request) {
        Product product = new Product(request.getName().trim(),
                request.getPrice(), request.getQuantity());
        return repository.save(product);
    }

    @Transactional
    public Product update(Long id, ProductUpdateRequest request) {
        Product product = findById(id);
        product.setName(request.getName().trim());
        product.setPrice(request.getPrice());
        return repository.save(product);
    }

    @Transactional
    public Product changeStock(Long id, int change) {
        Product product = findById(id);

        if (change == 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Informe uma quantidade diferente de zero");
        }

        long newQuantity = (long) product.getQuantity() + change;

        if (newQuantity < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Estoque insuficiente");
        }
        if (newQuantity > Integer.MAX_VALUE) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Quantidade acima do limite permitido");
        }

        product.setQuantity((int) newQuantity);
        return repository.save(product);
    }

    @Transactional
    public void delete(Long id) {
        Product product = findById(id);
        repository.delete(product);
    }
}
