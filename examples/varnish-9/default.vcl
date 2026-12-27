vcl 4.1;

# Runs on the official varnish:9.1 Docker image. Select the Varnish Cache 9.1 target.
# TARGET: varnish-9.1
# EXPECT: vcl-removed-function
import tls;

backend origin {
    .host = "127.0.0.1";
    .port = "8080";
}

# Built-in subroutine of Varnish Cache 9.1: keep Range on every request but POST.
sub vcl_req_range {
    if (req.method != "POST") {
        return (hash);
    }
}

sub vcl_deliver {
    if (tls.is_tls()) {
        set resp.http.X-TLS = tls.version() + " " + tls.cipher();
    }
}

sub vcl_synth {
    # Removed in Varnish Cache 9.1: the quick fix writes set resp.body += "Not available";
    synthetic("Not available");
    return (deliver);
}
