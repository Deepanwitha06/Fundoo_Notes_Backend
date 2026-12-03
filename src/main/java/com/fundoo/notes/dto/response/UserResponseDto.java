package com.fundoo.notes.dto.response;

/**
 * Public user representation returned by registration endpoints,
 * intentionally omitting sensitive credential fields such as the password hash.
 *
 * @author Deepanwitha
 */
public class UserResponseDto {

    private Long id;
    private String firstName;
    private String email;

    public UserResponseDto() {
    }

    public UserResponseDto(Long userId, String firstName, String emailAddress) {
        this.id = userId;
        this.firstName = firstName;
        this.email = emailAddress;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long userId) {
        this.id = userId;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String emailAddress) {
        this.email = emailAddress;
    }
}
