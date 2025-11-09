import {NgModule} from '@angular/core';
import {RouterModule, Routes} from '@angular/router';
import {LoginComponent} from "./account/login/login.component";
import {CreateAccountComponent} from "./account/create-account/create-account.component";
import {LoggedOutGuard} from "./account/guard/logged-out.guard";
import {environment} from "../environments/environment";
import {BoardSelectionComponent} from "./boards/board-selection/board-selection.component";
import {LoggedInGuard} from "./account/guard/loggedin.guard";
import {BoardViewComponent} from "./boards/board-view/board-view.component";
import {PrivacyPolicyComponent} from "./legal/privacy-policy/privacy-policy.component";
import {LegalNotesComponent} from "./legal/legal-notes/legal-notes.component";
import {AttributionsComponent} from "./legal/attributions/attributions.component";
import {TestViewComponent} from "./general/test-view/test-view.component";
import {ForgotPasswordComponent} from "./account/forgot-password/forgot-password.component";
import {ResetPasswordComponent} from "./account/reset-password/reset-password.component";

export const routes: Routes = function(){
  let routes:Routes = [
    {path: "", component: BoardSelectionComponent, canActivate: [LoggedInGuard]},
    {path: "attributions", component: AttributionsComponent},
    {path: "board/:id", component: BoardViewComponent, canActivate: [LoggedInGuard]},
    {path: "privacy-policy", component: PrivacyPolicyComponent},
    {path: "legal-notice", component: LegalNotesComponent},
    {path: "login", component: LoginComponent, canActivate: [LoggedOutGuard]},
    {path: "register", component: CreateAccountComponent, canActivate: [LoggedOutGuard]},
    {path: "forgot-password", component: ForgotPasswordComponent, canActivate: [LoggedOutGuard]},
    {path: "resetPassword/:email/:key", component: ResetPasswordComponent, canActivate: [LoggedOutGuard]},
    {path: "**", redirectTo: environment.defaultRoute}
  ];
  if(!environment.production){
    routes.unshift({path: "test", component: TestViewComponent})
  }
  return routes;
}();

@NgModule({
  imports: [RouterModule.forRoot(routes)],
  exports: [RouterModule]
})
export class AppRoutingModule {
}
