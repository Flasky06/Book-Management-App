package bony.booksfx.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.time.LocalDate;
import java.util.UUID;

@JsonIgnoreProperties(ignoreUnknown = true)
public class StudentDto {
    private UUID id;
    private String firstName;
    private String lastName;
    private int idNo;
    private String phoneNo;

    private Gender gender;

    public StudentDto() {
        // Required for Jackson
    }

    public StudentDto(UUID id, String firstName, String lastName,
                      int idNo, String phoneNo, LocalDate dob, Gender gender) {
        this.id = id;
        this.firstName = firstName;
        this.lastName = lastName;
        this.idNo = idNo;
        this.phoneNo = phoneNo;
        this.gender = gender;
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public String getFirstName() { return firstName; }

    public void setFirstName(String firstName) { this.firstName = firstName; }

    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }

    public int getIdNo() { return idNo; }
    public void setIdNo(int idNo) { this.idNo = idNo; }

    public String getPhoneNo() { return phoneNo; }
    public void setPhoneNo(String phoneNo) { this.phoneNo = phoneNo; }


    public Gender getGender() { return gender; }
    public void setGender(Gender gender) { this.gender = gender; }

    @Override
    public String toString() {
        return firstName + " " + lastName + " (" + idNo + ")";
    }
}
