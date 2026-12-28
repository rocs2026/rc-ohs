package com.rocs.rc.ohs.view.auth;

import com.rocs.rc.ohs.app.facade.login.LoginFacade;
import com.rocs.rc.ohs.app.facade.login.impl.LoginFacadeImpl;
import com.rocs.rc.ohs.app.model.login.Login;
import com.rocs.rc.ohs.view.util.MessageFormatter;
import org.apache.commons.lang3.StringUtils;

import java.util.Scanner;

/**
 * Provides the command-line views for user login and password recovery.
 */
public final class LoginView {

    private static Scanner scanner = new Scanner(System.in);

    private static LoginFacade loginFacade = new LoginFacadeImpl();

    /**
     * Prevents instantiation of this utility class.
     */
    private LoginView() { }

    /**
     * Prompts the user for a username and password and attempts to authenticate
     * the credentials.
     *
     * @return the authenticated username, or an empty string if authentication
     *         fails or required input is missing
     */
    public static String login() {

        System.out.print("USERNAME: ");
        String username = scanner.nextLine();
        if (username.isEmpty()) {
            System.out.println(MessageFormatter.formatErrorMessage("Please enter username."));
            return StringUtils.EMPTY;
        }

        System.out.print("PASSWORD: ");
        String password = scanner.nextLine();
        if (password.isEmpty()) {
            System.out.println(MessageFormatter.formatErrorMessage("Please enter password."));
            return StringUtils.EMPTY;
        }

        Login login = loginFacade.login(username, password);

        if (login == null || !password.equals(login.getPassword())) {
            System.out.println(MessageFormatter.formatErrorMessage("Invalid username or password"));
            return StringUtils.EMPTY;
        }

        System.out.println(MessageFormatter.formatMessage("Login successful!"));
        return username;
    }

    /**
     * Prompts the user for account information and attempts to update the
     * account password.
     *
     * @return the username associated with the updated account, or an empty
     *         string if validation or password recovery fails
     */
    public static String forgotPassword() {

        System.out.print("EMAIL: ");
        String email = scanner.nextLine().trim();

        if (email.isEmpty()) {
            System.out.println(MessageFormatter.formatErrorMessage("Please enter email"));
            return StringUtils.EMPTY;
        }

        System.out.print("USERNAME: ");
        String username = scanner.nextLine().trim();

        if (username.isEmpty()) {
            System.out.println(MessageFormatter.formatErrorMessage("Please enter username"));
            return StringUtils.EMPTY;
        }

        System.out.print("NEW PASSWORD: ");
        String newPassword = scanner.nextLine();
        if (newPassword.isEmpty()) {
            System.out.println(MessageFormatter.formatErrorMessage("Please enter new password"));
            return StringUtils.EMPTY;
        }

        System.out.print("CONFIRM PASSWORD: ");
        String confirm = scanner.nextLine();
        if (!newPassword.equals(confirm)) {
            System.out.println(MessageFormatter.formatErrorMessage("Passwords do not match"));
            return StringUtils.EMPTY;
        }

        if (loginFacade.forgotPassword(email, username, newPassword)) {
            System.out.println(MessageFormatter.formatMessage("Password updated successfully"));
            return username;
        } else {
            System.out.println(MessageFormatter.formatErrorMessage("Email and username do not match any account"));
            return StringUtils.EMPTY;
        }
    }

}
