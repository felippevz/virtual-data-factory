package dev.felippevaz.vdf_api.services;

import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.BeanWrapper;
import org.springframework.beans.BeanWrapperImpl;
import org.springframework.data.jpa.repository.JpaRepository;

import java.beans.PropertyDescriptor;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

// Funções de apoio usadas pelos services
public final class Beans {

    private Beans() {
    }

    // "Agora" sem fração de segundo: o TIMESTAMP do MySQL arredonda os milissegundos,
    // o que poderia gravar um horário no futuro
    public static LocalDateTime agora() {
        return LocalDateTime.now().withNano(0);
    }

    // Usado no PUT: copia só os campos que vieram preenchidos (os nulos não apagam o que já existe).
    // O id nunca é copiado; "ignorar" lista outros campos que o PUT não pode alterar.
    public static void copiarNaoNulos(Object origem, Object destino, String... ignorar) {
        BeanWrapper wrapper = new BeanWrapperImpl(origem);
        List<String> ignorados = new ArrayList<>(List.of(ignorar));
        ignorados.add("id");

        for (PropertyDescriptor propriedade : wrapper.getPropertyDescriptors()) {
            if (wrapper.isReadableProperty(propriedade.getName())
                    && wrapper.getPropertyValue(propriedade.getName()) == null) {
                ignorados.add(propriedade.getName());
            }
        }

        BeanUtils.copyProperties(origem, destino, ignorados.toArray(String[]::new));
    }

    // Busca um registro referenciado no corpo da requisição (ex.: "motor": {"id": 1})
    public static <T> T buscar(JpaRepository<T, Integer> repository, Integer id, String nome) {
        if (id == null) {
            throw new RegraNegocioException("Informe " + nome);
        }
        return repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(nome + " " + id + " não encontrado(a)"));
    }
}
