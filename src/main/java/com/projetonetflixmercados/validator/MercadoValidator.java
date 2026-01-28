package com.projetonetflixmercados.validator;

import com.projetonetflixmercados.exception.ValidationException;
import com.projetonetflixmercados.dto.CreateMercadoRequest;
import com.projetonetflixmercados.dto.UpdateMercadoRequest;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;
import java.util.regex.Pattern;

/**
 * Validador de regras de negócio para Mercado.
 * Centraliza validações de coordenadas, endereços e dados geoespaciais.
 */
@Component
public class MercadoValidator {
    
    private static final Pattern EMAIL_PATTERN = 
        Pattern.compile("^[A-Za-z0-9+_.-]+@(.+)$");
    
    private static final Pattern PHONE_PATTERN = 
        Pattern.compile("^\\(?\\d{2}\\)?\\s?\\d{4,5}-?\\d{4}$");
    
    // Limites de coordenadas válidas para Brasil
    private static final BigDecimal LATITUDE_MIN = new BigDecimal("-33.7398");  // Rio Grande do Sul
    private static final BigDecimal LATITUDE_MAX = new BigDecimal("5.2716");    // Amazonas
    private static final BigDecimal LONGITUDE_MIN = new BigDecimal("-73.9830"); // Acre
    private static final BigDecimal LONGITUDE_MAX = new BigDecimal("-34.8176"); // Atlântico

    /**
     * Valida criação de novo mercado.
     */
    public void validateCreateMercado(CreateMercadoRequest request) {
        validateNome(request.getNome());
        validateDescricao(request.getDescricao());
        validateEndereco(request.getEndereco(), request.getBairro(), request.getEstado());
        validateCoordenadas(request.getLatitude(), request.getLongitude());
        validateContacto(request.getPhone1(), request.getPhone2(), request.getEmail());
        validateWebsite(request.getWebsite());
    }

    /**
     * Valida atualização de mercado.
     */
    public void validateUpdateMercado(UpdateMercadoRequest request) {
        if (request.getNome() != null) {
            validateNome(request.getNome());
        }
        if (request.getDescricao() != null) {
            validateDescricao(request.getDescricao());
        }
        if (request.getEndereco() != null) {
            validateEndereco(request.getEndereco(), request.getBairro(), request.getEstado());
        }
        if (request.getLatitude() != null || request.getLongitude() != null) {
            validateCoordenadas(request.getLatitude(), request.getLongitude());
        }
        if (request.getPhone1() != null || request.getPhone2() != null || request.getEmail() != null) {
            validateContacto(request.getPhone1(), request.getPhone2(), request.getEmail());
        }
        if (request.getWebsite() != null) {
            validateWebsite(request.getWebsite());
        }
    }

    /**
     * Valida nome do mercado.
     */
    private void validateNome(String nome) {
        if (nome == null || nome.trim().isEmpty()) {
            throw new ValidationException("Nome do mercado é obrigatório");
        }
        if (nome.trim().length() < 3) {
            throw new ValidationException("Nome do mercado deve ter no mínimo 3 caracteres");
        }
        if (nome.length() > 100) {
            throw new ValidationException("Nome do mercado não pode exceder 100 caracteres");
        }
    }

    /**
     * Valida descrição do mercado.
     */
    private void validateDescricao(String descricao) {
        if (descricao == null || descricao.trim().isEmpty()) {
            throw new ValidationException("Descrição do mercado é obrigatória");
        }
        if (descricao.trim().length() < 10) {
            throw new ValidationException("Descrição deve ter no mínimo 10 caracteres");
        }
        if (descricao.length() > 1000) {
            throw new ValidationException("Descrição não pode exceder 1000 caracteres");
        }
    }

    /**
     * Valida endereço do mercado.
     */
    private void validateEndereco(String endereco, String bairro, String estado) {
        if (endereco == null || endereco.trim().isEmpty()) {
            throw new ValidationException("Endereço é obrigatório");
        }
        if (endereco.trim().length() < 5) {
            throw new ValidationException("Endereço deve ter no mínimo 5 caracteres");
        }
        if (endereco.length() > 200) {
            throw new ValidationException("Endereço não pode exceder 200 caracteres");
        }
        
        if (bairro == null || bairro.trim().isEmpty()) {
            throw new ValidationException("Bairro é obrigatório");
        }
        if (bairro.length() > 100) {
            throw new ValidationException("Bairro não pode exceder 100 caracteres");
        }
        
        if (estado == null || estado.trim().isEmpty()) {
            throw new ValidationException("Estado é obrigatório");
        }
        if (estado.length() != 2 && estado.length() != 27) {
            throw new ValidationException("Estado inválido (use UF ou nome completo)");
        }
    }

    /**
     * Valida coordenadas geográficas.
     * Verifica se estão dentro dos limites do Brasil.
     */
    public void validateCoordenadas(BigDecimal latitude, BigDecimal longitude) {
        if (latitude == null) {
            throw new ValidationException("Latitude é obrigatória");
        }
        if (longitude == null) {
            throw new ValidationException("Longitude é obrigatória");
        }
        
        // Validar range de latitude
        if (latitude.compareTo(LATITUDE_MIN) < 0 || latitude.compareTo(LATITUDE_MAX) > 0) {
            throw new ValidationException(
                String.format("Latitude inválida. Deve estar entre %.4f e %.4f", 
                    LATITUDE_MIN, LATITUDE_MAX)
            );
        }
        
        // Validar range de longitude
        if (longitude.compareTo(LONGITUDE_MIN) < 0 || longitude.compareTo(LONGITUDE_MAX) > 0) {
            throw new ValidationException(
                String.format("Longitude inválida. Deve estar entre %.4f e %.4f", 
                    LONGITUDE_MIN, LONGITUDE_MAX)
            );
        }
    }

    /**
     * Valida dados de contato.
     */
    private void validateContacto(String phone1, String phone2, String email) {
        // Pelo menos um telefone é obrigatório
        if ((phone1 == null || phone1.trim().isEmpty()) && 
            (phone2 == null || phone2.trim().isEmpty())) {
            throw new ValidationException("Pelo menos um telefone é obrigatório");
        }
        
        // Validar phone1 se fornecido
        if (phone1 != null && !phone1.trim().isEmpty()) {
            if (!PHONE_PATTERN.matcher(phone1).matches()) {
                throw new ValidationException("Formato de telefone 1 inválido. Use: (XX) XXXXX-XXXX");
            }
        }
        
        // Validar phone2 se fornecido
        if (phone2 != null && !phone2.trim().isEmpty()) {
            if (!PHONE_PATTERN.matcher(phone2).matches()) {
                throw new ValidationException("Formato de telefone 2 inválido. Use: (XX) XXXXX-XXXX");
            }
        }
        
        // Email é obrigatório
        if (email == null || email.trim().isEmpty()) {
            throw new ValidationException("Email é obrigatório");
        }
        if (!EMAIL_PATTERN.matcher(email).matches()) {
            throw new ValidationException("Formato de email inválido");
        }
    }

    /**
     * Valida website (URL).
     */
    private void validateWebsite(String website) {
        if (website != null && !website.trim().isEmpty()) {
            if (!website.startsWith("http://") && !website.startsWith("https://")) {
                throw new ValidationException("Website deve começar com http:// ou https://");
            }
            if (website.length() > 255) {
                throw new ValidationException("Website não pode exceder 255 caracteres");
            }
        }
    }

    /**
     * Valida distância para busca de proximidade.
     */
    public void validateDistancia(Double distancia) {
        if (distancia == null || distancia <= 0) {
            throw new ValidationException("Distância deve ser maior que 0");
        }
        if (distancia > 50000) {
            throw new ValidationException("Distância máxima permitida é 50000 metros");
        }
    }

    /**
     * Valida limite de resultados para paginação.
     */
    public void validateLimit(Integer limit) {
        if (limit != null) {
            if (limit < 1) {
                throw new ValidationException("Limite deve ser maior que 0");
            }
            if (limit > 100) {
                throw new ValidationException("Limite máximo é 100 resultados");
            }
        }
    }

    /**
     * Calcula distância entre duas coordenadas usando Haversine.
     */
    public double calculateDistance(BigDecimal lat1, BigDecimal lon1, 
                                   BigDecimal lat2, BigDecimal lon2) {
        double R = 6371000; // Raio da Terra em metros
        
        double lat1Rad = Math.toRadians(lat1.doubleValue());
        double lat2Rad = Math.toRadians(lat2.doubleValue());
        double deltaLat = Math.toRadians(lat2.doubleValue() - lat1.doubleValue());
        double deltaLon = Math.toRadians(lon2.doubleValue() - lon1.doubleValue());
        
        double a = Math.sin(deltaLat / 2) * Math.sin(deltaLat / 2) +
                   Math.cos(lat1Rad) * Math.cos(lat2Rad) *
                   Math.sin(deltaLon / 2) * Math.sin(deltaLon / 2);
        
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        
        return R * c;
    }
}
