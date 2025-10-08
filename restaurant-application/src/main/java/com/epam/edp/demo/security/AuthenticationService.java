package com.epam.edp.demo.security;

import com.amazonaws.services.cognitoidp.model.UnauthorizedException;
import com.amazonaws.services.dynamodbv2.model.AttributeValue;
import com.amazonaws.services.kms.model.ConflictException;
import com.epam.edp.demo.aws_dynamodb_s3.UserServiceAWS;
import com.epam.edp.demo.aws_dynamodb_s3.WaiterServiceAWS;
import com.epam.edp.demo.dto.SignInRequest;
import com.epam.edp.demo.dto.SignInResponse;
import com.epam.edp.demo.dto.SignUpRequest;
import com.epam.edp.demo.dto.SignupResponse;
import com.epam.edp.demo.entity.Users;
import lombok.RequiredArgsConstructor;
import org.apache.coyote.BadRequestException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Optional;
import java.util.regex.Pattern;

@Service
public class AuthenticationService{

    private static final Pattern EMAIL_PATTERN = Pattern.compile("^(?!.*\\.\\.)[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    private UserServiceAWS userServiceAWS;

    private WaiterServiceAWS waiterServiceAWS;

    private final PasswordEncoder passwordEncoder;

    private final AuthenticationManager authenticationManager;

    public AuthenticationService(PasswordEncoder passwordEncoder, AuthenticationManager authenticationManager, UserServiceAWS userServiceAWS, WaiterServiceAWS waiterServiceAWS, JWTService jwtService) {
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.userServiceAWS = userServiceAWS;
        this.waiterServiceAWS = waiterServiceAWS;
        this.jwtService = jwtService;
    }

    @Autowired
    private JWTService jwtService;

    public SignupResponse SignUp(SignUpRequest signUpRequest) throws BadRequestException {

        if (!isValidSignUp(signUpRequest)){
            return null;
        }

        Optional<Users> userPresent = userServiceAWS.findByEmail(signUpRequest.email());

        if (userPresent.isPresent()) {
            return new SignupResponse("user is already present");
        }


        Map<String , AttributeValue> waiterPresent = waiterServiceAWS.findByEmail(signUpRequest.email());
        Users user = new Users(
                signUpRequest.email(),
                signUpRequest.firstName(),
                signUpRequest.lastName(),
                "Customer",
                passwordEncoder.encode(signUpRequest.password()));

        if (waiterPresent!=null) {
            user.setRole("Waiter");
        }
        userServiceAWS.createUser(user);
        return new SignupResponse("User registered successfully");
    }

    public SignInResponse SignIn(SignInRequest signInRequest) throws BadRequestException {
        if (!isValidSignIn(signInRequest)){
            throw new IllegalArgumentException("user is null !!");
        }
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            signInRequest.email(),
                            signInRequest.password()
                    )
            );
        } catch (UnauthorizedException e) {
            throw new UnauthorizedException("Invalid email or password");  // 👈 handle properly
        }
        Optional<Users> user = userServiceAWS.findByEmail(signInRequest.email());
        if (user.isEmpty()) {
            throw new UnauthorizedException("User not found");
        }

        //generate token
        String accessToken = jwtService.generateToken(user.get());

        SignInResponse response = new SignInResponse();
        response.setAccessToken(accessToken);
        response.setPasswordChangeToken(accessToken);
        response.setUsername(user.get().getFirstName() + " " + user.get().getLastName());
        response.setRole(user.get().getRole());
        return response;
    }

    private boolean isValidSignIn(SignInRequest user) throws BadRequestException {

        if ((user.email() == null || user.email().trim().isEmpty()) && (user.password() == null || user.password().trim().isEmpty())){
            throw new BadRequestException("Invalid Request Body");
        }

        if (user.email() == null || user.email().trim().isEmpty()) {
            throw new BadRequestException("Email is required");
        }
        if (user.password() == null || user.password().trim().isEmpty()) {
            throw new BadRequestException("Password is required");
        }

        if (!EMAIL_PATTERN.matcher(user.email()).matches()) {
            throw new BadRequestException("Invalid email format");
        }

        String password = user.password();
        // Length validation (8-16 characters)
        if ((password.length() < 8 || password.length() > 16) ||(!password.matches(".*[A-Z].*"))||(!password.matches(".*[a-z].*"))||(!password.matches(".*\\d.*"))||(!password.matches(".*[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>/?].*"))){
            throw new BadRequestException("Password is invalid");
        }
        else{
            return true;
        }
    }

    public boolean isValidSignUp(SignUpRequest user) throws BadRequestException {
        if (user.email() == null || user.email().trim().isEmpty()) {
            throw new BadRequestException("Email is required");
        }
        if (user.firstName() == null || user.firstName().trim().isEmpty()) {
            throw new BadRequestException("First name is required");
        }
        if (user.lastName() == null || user.lastName().trim().isEmpty()) {
            throw new BadRequestException("Last name is required");
        }
        if (user.password() == null || user.password().trim().isEmpty()) {
            throw new BadRequestException("Password is required");
        }
        if (user.firstName().length()>50) {
            throw new BadRequestException("First name is too long");
        }
        if (user.lastName().length()>50) {
            throw new BadRequestException("Last name is too long");
        }
        if (!user.firstName().matches("[a-zA-Z\\s\\-']+")) {
            throw new BadRequestException("First name contains invalid characters");
        }
        if (!user.lastName().matches("[a-zA-Z\\s\\-']+")) {
            throw new BadRequestException("Last name contains invalid characters");
        }

        if (!EMAIL_PATTERN.matcher(user.email()).matches()) {
            throw new BadRequestException("Email format is incorrect");
        }
        // Password validations
        String password = user.password();
        // Length validation (8-16 characters)
        if ((password.length() < 8 || password.length() > 16) ||(!password.matches(".*[A-Z].*"))||(!password.matches(".*[a-z].*"))||(!password.matches(".*\\d.*"))||(!password.matches(".*[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>/?].*"))){
            throw new BadRequestException("Password does not meet strength requirements");
        }
        else{
            return true;
        }
    }
}
