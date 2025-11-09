import { Injectable } from '@angular/core';
import { ActivatedRouteSnapshot, CanActivate, Router, RouterStateSnapshot, UrlTree } from '@angular/router';
import { Observable } from 'rxjs';
import {WebSocketService} from "../../general/services/api/web-socket-service";
import {environment} from "../../../environments/environment";

/**
 * Only allows a route to be activated if the user is logged out /
 * there is no user authenticated connection
 */
@Injectable({
  providedIn: 'root'
})
export class LoggedOutGuard implements CanActivate {

  constructor(
    private webSocketService: WebSocketService,
    private router: Router
  ){

  }
  canActivate(
    route: ActivatedRouteSnapshot,
    state: RouterStateSnapshot): Observable<boolean | UrlTree> | Promise<boolean | UrlTree> | boolean | UrlTree {
    if (this.webSocketService.isAuthenticated()){
      this.router.navigate([environment.defaultRoute])
      return false
    }
    return true;
  }

}
