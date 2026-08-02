package reniec.sechura.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "reniec.api")
public class ReniecProperties {
    private String url = "https://api.perudevs.com";
    private String key = "";
    private int timeout = 30;
    private boolean enabled = false;

    public String getUrl() { 
        return url; 
    }
    
    public void setUrl(String url) { 
        this.url = url; 
    }

    public String getKey() { 
        return key; 
    }
    
    public void setKey(String key) { 
        this.key = key; 
    }

    public int getTimeout() { 
        return timeout; 
    }
    
    public void setTimeout(int timeout) { 
        this.timeout = timeout; 
    }

    public boolean isEnabled() { 
        return enabled; 
    }
    
    public void setEnabled(boolean enabled) { 
        this.enabled = enabled; 
    }
}
