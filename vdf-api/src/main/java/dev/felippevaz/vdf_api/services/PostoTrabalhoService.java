package dev.felippevaz.vdf_api.services;

import dev.felippevaz.vdf_api.models.PostoTrabalho;
import dev.felippevaz.vdf_api.repositories.PostoTrabalhoRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PostoTrabalhoService {

    private final PostoTrabalhoRepository repository;

    public PostoTrabalhoService(PostoTrabalhoRepository repository) {
        this.repository = repository;
    }

    public List<PostoTrabalho> findAll() {
        return this.repository.findAllByOrderByOrdemAsc();
    }

    public PostoTrabalho createPostoTrabalho(PostoTrabalho entity) {
        return this.repository.save(entity);
    }

    public PostoTrabalho readPostoTrabalho(Integer id) {
        return getPostoTrabalho(id);
    }

    public PostoTrabalho updatePostoTrabalho(Integer id, PostoTrabalho updated) {

        PostoTrabalho entity = getPostoTrabalho(id);

        Beans.copiarNaoNulos(updated, entity);

        return this.repository.save(entity);
    }

    public void deletePostoTrabalho(Integer id) {
        this.repository.delete(getPostoTrabalho(id));
    }

    private PostoTrabalho getPostoTrabalho(Integer id) {
        return repository.findById(id)
                .orElseThrow( () -> new EntityNotFoundException("PostoTrabalho not found"));
    }
}
