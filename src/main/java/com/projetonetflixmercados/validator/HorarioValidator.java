package com.projetonetflixmercados.validator;

import com.projetonetflixmercados.exception.ValidationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.DayOfWeek;
import java.time.LocalTime;

/**
 * Validador para Horários de funcionamento dos mercados.
 */
@Slf4j
@Component
public class HorarioValidator {

    /**
     * Valida dados completos para criação de horário.
     */
    public void validateCreateHorario(DayOfWeek diaSemana, LocalTime horaAbertura, LocalTime horaFechamento, Boolean aberto) {
        log.debug("Validando criação de horário: dia={}, abertura={}, fechamento={}", 
                diaSemana, horaAbertura, horaFechamento);

        validateDiaSemana(diaSemana);
        validateHoraAbertura(horaAbertura);
        validateHoraFechamento(horaFechamento);
        validateHoras(horaAbertura, horaFechamento);
    }

    /**
     * Valida dados parciais para atualização de horário.
     */
    public void validateUpdateHorario(LocalTime horaAbertura, LocalTime horaFechamento) {
        log.debug("Validando atualização de horário: abertura={}, fechamento={}", 
                horaAbertura, horaFechamento);

        if (horaAbertura != null) {
            validateHoraAbertura(horaAbertura);
        }
        if (horaFechamento != null) {
            validateHoraFechamento(horaFechamento);
        }
        if (horaAbertura != null && horaFechamento != null) {
            validateHoras(horaAbertura, horaFechamento);
        }
    }

    /**
     * Valida dia da semana.
     */
    public void validateDiaSemana(DayOfWeek diaSemana) {
        if (diaSemana == null) {
            throw new ValidationException("Dia da semana é obrigatório");
        }
        log.debug("Dia da semana validado: {}", diaSemana);
    }

    /**
     * Valida hora de abertura.
     */
    public void validateHoraAbertura(LocalTime horaAbertura) {
        if (horaAbertura == null) {
            throw new ValidationException("Hora de abertura é obrigatória");
        }
        if (horaAbertura.isBefore(LocalTime.of(0, 0)) || horaAbertura.isAfter(LocalTime.of(23, 59))) {
            throw new ValidationException("Hora de abertura deve estar entre 00:00 e 23:59");
        }
        log.debug("Hora de abertura validada: {}", horaAbertura);
    }

    /**
     * Valida hora de fechamento.
     */
    public void validateHoraFechamento(LocalTime horaFechamento) {
        if (horaFechamento == null) {
            throw new ValidationException("Hora de fechamento é obrigatória");
        }
        if (horaFechamento.isBefore(LocalTime.of(0, 0)) || horaFechamento.isAfter(LocalTime.of(23, 59))) {
            throw new ValidationException("Hora de fechamento deve estar entre 00:00 e 23:59");
        }
        log.debug("Hora de fechamento validada: {}", horaFechamento);
    }

    /**
     * Valida que hora de abertura é anterior à hora de fechamento.
     */
    public void validateHoras(LocalTime horaAbertura, LocalTime horaFechamento) {
        if (horaAbertura.isAfter(horaFechamento)) {
            throw new ValidationException("Hora de abertura não pode ser posterior à hora de fechamento");
        }
        if (horaAbertura.equals(horaFechamento)) {
            throw new ValidationException("Hora de abertura e fechamento não podem ser iguais");
        }
        log.debug("Horários validados com sucesso");
    }

    /**
     * Verifica se mercado está aberto em um horário específico.
     */
    public boolean isMercadoAberto(LocalTime horaAbertura, LocalTime horaFechamento, LocalTime horaAtual) {
        if (horaAbertura == null || horaFechamento == null || horaAtual == null) {
            return false;
        }
        return horaAtual.isAfter(horaAbertura) && horaAtual.isBefore(horaFechamento);
    }

    /**
     * Valida dia especial (feriado).
     */
    public void validateDiaEspecial(String descricaoDia, Boolean funcionando) {
        if (descricaoDia == null || descricaoDia.isBlank()) {
            throw new ValidationException("Descrição do dia especial é obrigatória");
        }
        if (descricaoDia.length() < 3 || descricaoDia.length() > 100) {
            throw new ValidationException("Descrição do dia especial deve ter entre 3 e 100 caracteres");
        }
        if (funcionando == null) {
            throw new ValidationException("Indicativo de funcionamento é obrigatório para dias especiais");
        }
        log.debug("Dia especial validado: {}", descricaoDia);
    }

    /**
     * Calcula intervalo de funcionamento em horas.
     */
    public Integer calculateIntervaloFuncionamento(LocalTime horaAbertura, LocalTime horaFechamento) {
        if (horaAbertura == null || horaFechamento == null) {
            return null;
        }
        return horaFechamento.getHour() - horaAbertura.getHour();
    }
}
