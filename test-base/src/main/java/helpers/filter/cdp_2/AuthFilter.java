package helpers.filter.cdp_2;

import authorization.cdp_2.TokenProvider;
import io.restassured.filter.Filter;
import io.restassured.filter.FilterContext;
import io.restassured.response.Response;
import io.restassured.specification.FilterableRequestSpecification;
import io.restassured.specification.FilterableResponseSpecification;

import static authorization.cdp_2.TokenProvider.getTokenForServiceUser;

public class AuthFilter implements Filter {

    private static final String AUTH_HEADER = "Authorization";
    private static final String TOKEN_PATH_MARKER = "/protocol/openid-connect/token";

    private final int userId;

    public AuthFilter(int userId) {
        this.userId = userId;
    }

    @Override
    public Response filter(FilterableRequestSpecification req,
                           FilterableResponseSpecification res,
                           FilterContext ctx) {

        if (isTokenRequest(req)) {
            return ctx.next(req, res);
        }

        // перезаписываем Authorization
        req.header(AUTH_HEADER, getTokenForServiceUser(userId));
        Response response = ctx.next(req, res);

        // 401 -> сбрасываем access -> повторяем 1 раз
        if (response.statusCode() == 401) {
            TokenProvider.invalidateAccess(userId);

            req.header(AUTH_HEADER, getTokenForServiceUser(userId));
            response = ctx.next(req, res);
        }

        return response;
    }

    private boolean isTokenRequest(FilterableRequestSpecification req) {
        String uri = req.getURI();
        return uri != null && uri.contains(TOKEN_PATH_MARKER);
    }
}
