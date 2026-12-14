package io.maven;

import java.util.ArrayList;
import java.util.List;

import org.keycloak.Config.Scope;
import org.keycloak.authentication.Authenticator;
import org.keycloak.authentication.AuthenticatorFactory;
import org.keycloak.models.AuthenticationExecutionModel.Requirement;
import org.keycloak.models.AuthenticationExecutionModel;
import org.keycloak.models.KeycloakSession;
import org.keycloak.models.KeycloakSessionFactory;
import org.keycloak.provider.ProviderConfigProperty;

public class BlockEmailAuthenticatorFactory implements AuthenticatorFactory
{
    private static final String PROVIDER_ID = "block-email-authenticator";

    @Override
    public Authenticator create(KeycloakSession session)
    {
        return new BlockEmailAuthenticator();
    }

    @Override
    public void init(Scope config)
    {}

    @Override
    public void postInit(KeycloakSessionFactory factory)
    {}

    @Override
    public void close()
    {}

    @Override
    public String getId()
    {
        return PROVIDER_ID;
    }

    @Override
    public String getDisplayType()
    {
        return "---Block Specific Email Domain---";
    }

    @Override
    public String getReferenceCategory()
    {
        return null;
    }

    @Override
    public boolean isConfigurable()
    {
        return true;
    }

    @Override
    public Requirement[] getRequirementChoices()
    {
        return new AuthenticationExecutionModel.Requirement[] {
                AuthenticationExecutionModel.Requirement.REQUIRED,
                AuthenticationExecutionModel.Requirement.ALTERNATIVE,
                AuthenticationExecutionModel.Requirement.DISABLED
        };
    }

    @Override
    public boolean isUserSetupAllowed()
    {
        return false;
    }

    @Override
    public String getHelpText()
    {
        return "---Blocks users with a specifics email domain.---";
    }

    @Override
    public List<ProviderConfigProperty> getConfigProperties()
    {
        ProviderConfigProperty prop = new ProviderConfigProperty();
        prop.setName("blockedDomain");
        prop.setLabel("Blocked Domain");
        prop.setType(ProviderConfigProperty.STRING_TYPE);
        prop.setDefaultValue("block.com");
        prop.setHelpText("Email domain to block (e.g. block.com)");

        List<ProviderConfigProperty> list = new ArrayList<>();
        list.add(prop);
        return list;
    }
}
