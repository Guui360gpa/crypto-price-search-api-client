package br.com.cryptopricesearch.handler;

import br.com.cryptopricesearch.exception.EmailAlreadyExistsException;
import br.com.cryptopricesearch.exception.InvalidCredentialsException;
import br.com.cryptopricesearch.exception.CoinGeckoRateLimitException;
import br.com.cryptopricesearch.exception.CoinGeckoUnavailableException;
import br.com.cryptopricesearch.exception.CoinNotFoundException;
import br.com.cryptopricesearch.exception.InvalidCoinGeckoRequestException;
import br.com.cryptopricesearch.exception.UserNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(EmailAlreadyExistsException.class)
    public ProblemDetail handleEmailAlreadyExists() {
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(
                HttpStatus.CONFLICT,
                "Email is already registered"
        );
        problemDetail.setTitle("Registration failed");
        return problemDetail;
    }

    @ExceptionHandler(InvalidCredentialsException.class)
    public ProblemDetail handleInvalidCredentials() {
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(
                HttpStatus.UNAUTHORIZED,
                "Invalid email or password"
        );
        problemDetail.setTitle("Authentication failed");
        return problemDetail;
    }

    // Token valido de uma conta que nao existe mais: o cliente deve descartar o token
    @ExceptionHandler(UserNotFoundException.class)
    public ProblemDetail handleUserNotFound() {
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(
                HttpStatus.UNAUTHORIZED,
                "The account for this token no longer exists"
        );
        problemDetail.setTitle("Unauthorized");
        return problemDetail;
    }

    @ExceptionHandler(AuthenticationException.class)
    public ProblemDetail handleAuthentication() {
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(
                HttpStatus.UNAUTHORIZED,
                "A valid bearer token is required to access this resource."
        );
        problemDetail.setTitle("Unauthorized");
        return problemDetail;
    }

    @ExceptionHandler(CoinNotFoundException.class)
    public ProblemDetail handleCoinNotFound() {
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(
                HttpStatus.NOT_FOUND,
                "Coin or currency was not found"
        );
        problemDetail.setTitle("Price unavailable");
        return problemDetail;
    }

    @ExceptionHandler(InvalidCoinGeckoRequestException.class)
    public ProblemDetail handleInvalidCoinGeckoRequest() {
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST,
                "One or more request parameters were rejected by the external service."
        );
        problemDetail.setTitle("Invalid request parameters");
        return problemDetail;
    }

    @ExceptionHandler(CoinGeckoRateLimitException.class)
    public ProblemDetail handleCoinGeckoRateLimit() {
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(
                HttpStatus.TOO_MANY_REQUESTS,
                "The external service request limit was reached. Please try again later."
        );
        problemDetail.setTitle("Too many requests");
        return problemDetail;
    }

    @ExceptionHandler(CoinGeckoUnavailableException.class)
    public ProblemDetail handleCoinGeckoUnavailable() {
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(
                HttpStatus.SERVICE_UNAVAILABLE,
                "The external service is temporarily unavailable."
        );
        problemDetail.setTitle("External service unavailable");
        return problemDetail;
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ProblemDetail handleMissingParameter(MissingServletRequestParameterException exception) {
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST,
                "Required parameter '" + exception.getParameterName() + "' is missing"
        );
        problemDetail.setTitle("Missing request parameter");
        return problemDetail;
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ProblemDetail handleTypeMismatch(MethodArgumentTypeMismatchException exception) {
        String detail = "Parameter '" + exception.getName() + "' has an invalid value";

        Class<?> requiredType = exception.getRequiredType();
        if (requiredType != null && requiredType.isEnum()) {
            String acceptedValues = Arrays.stream(requiredType.getEnumConstants())
                    .map(Object::toString)
                    .collect(Collectors.joining(", "));
            detail += ". Accepted values: " + acceptedValues;
        }

        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, detail);
        problemDetail.setTitle("Invalid request parameter");
        return problemDetail;
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleValidation(MethodArgumentNotValidException exception) {
        Map<String, String> errors = new LinkedHashMap<>();
        exception.getBindingResult().getFieldErrors().forEach(error ->
                // Falha de conversao (ex.: texto em campo numerico): a mensagem padrao do Spring e tecnica
                errors.put(error.getField(), error.isBindingFailure() ? "invalid value" : error.getDefaultMessage())
        );

        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST,
                "The request contains invalid fields"
        );
        problemDetail.setTitle("Validation failed");
        problemDetail.setProperty("errors", errors);
        return problemDetail;
    }
}
