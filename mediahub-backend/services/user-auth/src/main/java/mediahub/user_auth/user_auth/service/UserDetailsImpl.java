package mediahub.user_auth.user_auth.service;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Objects;
import java.util.Set;


import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import java.util.List;
import org.springframework.security.core.userdetails.UserDetails;


import com.fasterxml.jackson.annotation.JsonIgnore;

import mediahub.user_auth.user_auth.model.User;


public class UserDetailsImpl implements UserDetails {
    private static final long serialVersionUID = 1L;

    private String userId;
    
    private String email;

    @JsonIgnore
    private String password;

    private Collection<? extends GrantedAuthority> authorities;

    private String role;
    public UserDetailsImpl(String userId, String role, String email, String password,
                           Collection<? extends GrantedAuthority> authorities) {
        this.email = email;
        this.password = password;
        this.authorities = authorities;
    }

    public static UserDetailsImpl build(User user) {
    	
        List<GrantedAuthority> authorities = new ArrayList<GrantedAuthority>();
        authorities.add(new SimpleGrantedAuthority(user.getRole().name()));
        return new UserDetailsImpl(
        		user.getUserId(),
        		user.getRole().name(),
                user.getEmail(),
                user.getPassword(),
                authorities);
    }
    
   

    public UserDetailsImpl() {

	}

	public static long getSerialversionuid() {
		return serialVersionUID;
	}



	public void setUserName(String email) {
		this.email = email;
	}

	public void setPassword(String password) {
		this.password = password;
	}

	public void setAuthorities(Collection<? extends GrantedAuthority> authorities) {
		this.authorities = authorities;
	}

	@Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }


	
    public String getUsername() {
		return email;
	}

	@Override
    public String getPassword() {
        return password;
    }
	
	


    public String getUserId() {
		return userId;
	}

	public void setUserId(String userId) {
		this.userId = userId;
	}
	
	

	public String getRole() {
		return role;
	}

	public void setRole(String role) {
		this.role = role;
	}

	@Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }
    

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (o == null || getClass() != o.getClass())
            return false;
        UserDetailsImpl user = (UserDetailsImpl) o;
        return Objects.equals(email, user.email);
    }

	@Override
	public String toString() {
		return "UserDetailsImpl [email=" + email + ", password=" + password + ", authorities=" + authorities + "]";
	}




    


    
    

}