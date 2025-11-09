import {Injectable} from '@angular/core';
import {ActivatedRouteSnapshot, CanActivate, Router, RouterStateSnapshot, UrlTree} from '@angular/router';
import {Observable} from 'rxjs';
import {WebSocketService} from "../../general/services/api/web-socket-service";
import {QUERY_PARAM_RETURN_TO} from "../services/api/user.service";

/**
 * Only allows a route to be activated if the user is logged in /
 * there is a user authenticated connection
 */
@Injectable({
  providedIn: 'root'
})
export class LoggedInGuard implements CanActivate {
  constructor(
    private webSocketService: WebSocketService,
    private router: Router
  ) {

  }

  canActivate(
    route: ActivatedRouteSnapshot,
    state: RouterStateSnapshot): Observable<boolean | UrlTree> | Promise<boolean | UrlTree> | boolean | UrlTree {
    if (!this.webSocketService.isAuthenticated()) {
      let queryParams = undefined
      if (state.url && state.url != "/") {
        queryParams = {queryParams: {[QUERY_PARAM_RETURN_TO]: state.url}}
      }
      this.router.navigate(["login"], queryParams)
      return false
    }
    return true;
  }

}
