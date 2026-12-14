package io.maven;

import org.keycloak.authentication.AuthenticationFlowContext;
import org.keycloak.authentication.AuthenticationFlowError;
import org.keycloak.authentication.Authenticator;
// import org.keycloak.broker.provider.util.SimpleHttp.Response;
import jakarta.ws.rs.core.Response;
import org.keycloak.models.KeycloakSession;
import org.keycloak.models.RealmModel;
import org.keycloak.models.UserModel;

public class BlockEmailAuthenticator implements Authenticator
{

    @Override
    public void close()
    {}

    @Override
    public void action(AuthenticationFlowContext context)
    {}

    @Override
    public void authenticate(AuthenticationFlowContext context)
    {
        UserModel user = context.getUser();

        if (user != null && user.getEmail() != null) {
            String email = user.getEmail();

            String blockedDomain = "block.com";
            if (context.getAuthenticatorConfig() != null) {
                String configValue = context.getAuthenticatorConfig()
                        .getConfig().get("blockedDomain");
                if (configValue != null && !configValue.isEmpty()) {
                    blockedDomain = configValue;
                }
            }

            if (email.endsWith("@" + blockedDomain)) {
                Response challenge = context.form()
                        .setError("Login with this email domain is not allowed")
                        .createErrorPage(Response.Status.FORBIDDEN);

                context.failureChallenge(AuthenticationFlowError.INVALID_USER, challenge);

                return;
            }
        }

        context.success();
    }

    @Override
    public boolean configuredFor(KeycloakSession session, RealmModel realm, UserModel user)
    {
        return true;
    }

    @Override
    public boolean requiresUser()
    {
        return true;
    }

    @Override
    public void setRequiredActions(KeycloakSession session, RealmModel realm, UserModel user)
    {}

}