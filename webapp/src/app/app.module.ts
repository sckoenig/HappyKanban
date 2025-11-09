import {NgModule} from '@angular/core';
import {BrowserModule} from '@angular/platform-browser';

import {AppRoutingModule} from './app-routing.module';
import {AppComponent} from './app.component';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {BoardSelectionComponent} from './boards/board-selection/board-selection.component';
import {LoginComponent} from './account/login/login.component';
import {MatFormFieldModule} from '@angular/material/form-field';
import {MatInputModule} from '@angular/material/input';
import {MatButtonModule} from '@angular/material/button';
import {FormsModule, ReactiveFormsModule} from '@angular/forms';
import {CreateAccountComponent} from './account/create-account/create-account.component';
import {AppFooterComponent} from './app-footer/app-footer.component';
import {HttpClientModule} from '@angular/common/http';
import {MatOptionModule, MatRippleModule} from "@angular/material/core";
import {WebSocketService} from "./general/services/api/web-socket-service";
import {WebSocketServiceImpl} from "./general/services/impl/web-socket-impl.service";
import {BoardComponent} from './boards/board/board.component';
import {MatIconModule} from "@angular/material/icon";
import {UpdateBoardComponent} from './boards/board-selection/update-board/update-board.component';
import {MatDialogModule} from '@angular/material/dialog';
import {YesNoDialogComponent} from './general/yes-no-dialog/yes-no-dialog.component';
import {SimpleInputDialogComponent} from './general/simple-input-dialog/simple-input-dialog.component';
import {A11yModule} from "@angular/cdk/a11y";
import {UserService} from "./account/services/api/user.service";
import {UserServiceImpl} from "./account/services/impl/user.service-impl";
import {BoardService} from "./boards/services/api/board.service";
import {BoardServiceImpl} from "./boards/services/impl/board.service-impl";
import {PrivacyPolicyComponent} from './legal/privacy-policy/privacy-policy.component';
import {LegalNotesComponent} from './legal/legal-notes/legal-notes.component';
import {AttributionsComponent} from './legal/attributions/attributions.component';
import {BoardViewComponent} from './boards/board-view/board-view.component';
import {NavBarComponent} from "./general/nav-bar/nav-bar.component";
import {ColumnComponent} from "./column/column/column.component";
import {ColumnService} from "./column/services/api/column.service";
import {ColumnServiceImpl} from "./column/services/impl/column.service-impl";
import {UpdateColumnDialogComponent} from './column/update-column-dialog/update-column-dialog.component';
import {CardComponent} from './cards/card/card.component';
import {CardService} from "./cards/services/api/card.service";
import {CardServiceImpl} from "./cards/services/impl/card.service-impl";
import {
  CreateOrUpdateCardDialogComponent
} from './cards/create-or-update-card-dialog/create-or-update-card-dialog.component';
import {CardInfoDialogComponent} from './cards/card-info-dialog/card-info-dialog.component';
import {DragDropModule} from "@angular/cdk/drag-drop";
import {MatSelectModule} from "@angular/material/select";
import {BoardMembersComponent} from './account/board-members/board-members.component';
import {InviteDialogComponent} from './account/invite-dialog/invite-dialog.component';
import {BoardAccessService} from "./account/services/api/board-access.service";
import {BoardAccessServiceImpl} from "./account/services/impl/board-access.service-impl";
import {LeaveBoardDialogComponent} from "./boards/leave-board-dialog/leave-board-dialog.component";
import {NgxEchartsModule} from "ngx-echarts";
import {AddMoodComponent} from './mood/add-mood/add-mood.component'
import {ViewMoodComponent} from './mood/view-mood/view-mood.component';
import {MatDatepickerModule} from "@angular/material/datepicker";
import {MatMomentDateModule} from "@angular/material-moment-adapter";
import {TestViewComponent} from './general/test-view/test-view.component';
import {MoodService} from "./mood/services/api/mood.service";
import {MoodImplService} from "./mood/services/impl/mood-impl.service";
import {InfoDialogComponent} from "./general/info-dialog/info-dialog.component";
import {UpdateAccountDialogComponent} from './account/update-account-dialog/update-account-dialog.component';
import {ChangePasswordDialogComponent} from './account/change-password-dialog/change-password-dialog.component';
import {MatSnackBarModule} from "@angular/material/snack-bar";
import {MatTooltipModule} from "@angular/material/tooltip";
import {LabelsComponent} from './boards/labels/labels.component';
import {UpdateLabelComponent} from './boards/labels/update-label/update-label.component';
import {LabelService} from "./boards/services/api/label.service";
import {LabelServiceImpl} from "./boards/services/impl/label.service-impl";
import {ColorPickerModule} from "@iplab/ngx-color-picker";
import {
  ColorPickerDialogComponent
} from './boards/labels/update-label/color-picker-dialog/color-picker-dialog.component';
import {FilterDialogComponent} from "./boards/board-view/filter-dialog/filter-dialog.component";
import {MatChipsModule} from '@angular/material/chips';
import {MatAutocompleteModule} from "@angular/material/autocomplete";
import {BoardStateService} from "./account/services/api/board-state.service";
import {BoardStateServiceImpl} from "./account/services/impl/board-state.service-impl";
import {MOCK_BOARD_STATE_SERVICE_PROVIDER} from "../../test/app/account/services/impl/mock-board-state.service";
import { ForgotPasswordComponent } from './account/forgot-password/forgot-password.component';
import { ResetPasswordComponent } from './account/reset-password/reset-password.component';

export const USER_SERVICE_PROVIDER =
  {provide: UserService, useExisting: UserServiceImpl};

export const WEB_SOCKET_SERVICE_PROVIDER =
  {provide: WebSocketService, useExisting: WebSocketServiceImpl}

export const BOARD_SERVICE_PROVIDER =
  {provide: BoardService, useExisting: BoardServiceImpl}

export const LABEL_SERVICE_PROVIDER =
  {provide: LabelService, useExisting: LabelServiceImpl}

export const COLUMN_SERVICE_PROVIDER =
  {provide: ColumnService, useExisting: ColumnServiceImpl}

export const CARD_SERVICE_PROVIDER =
  {provide: CardService, useExisting: CardServiceImpl}

export const BOARD_ACCESS_SERVICE_PROVIDER =
  {provide: BoardAccessService, useExisting: BoardAccessServiceImpl}
// @ts-ignore
export const isChrome = !!window.chrome;

export const MOOD_SERVICE_PROVIDER =
  {provide: MoodService, useExisting: MoodImplService}

export const BOARD_STATE_SERVICE_PROVIDER =
  {provide: BoardStateService, useExisting: BoardStateServiceImpl}


@NgModule({
  declarations: [
    AppComponent,
    BoardSelectionComponent,
    AppComponent,
    LoginComponent,
    CreateAccountComponent,
    AppFooterComponent,
    BoardComponent,
    UpdateBoardComponent,
    YesNoDialogComponent,
    SimpleInputDialogComponent,
    PrivacyPolicyComponent,
    LegalNotesComponent,
    AttributionsComponent,
    BoardViewComponent,
    NavBarComponent,
    ColumnComponent,
    UpdateColumnDialogComponent,
    CardComponent,
    CreateOrUpdateCardDialogComponent,
    CardInfoDialogComponent,
    CardInfoDialogComponent,
    UpdateAccountDialogComponent,
    AddMoodComponent,
    ViewMoodComponent,
    TestViewComponent,
    InfoDialogComponent,
    BoardMembersComponent,
    InviteDialogComponent,
    LeaveBoardDialogComponent,
    ChangePasswordDialogComponent,
    FilterDialogComponent,
    ChangePasswordDialogComponent,
    ForgotPasswordComponent,
    ResetPasswordComponent,
    LabelsComponent,
    UpdateLabelComponent,
    ColorPickerDialogComponent,
  ],
  imports: [
    MatMomentDateModule,
    NgxEchartsModule.forRoot({
      echarts: () => import('echarts'),
    }),
    HttpClientModule,
    ReactiveFormsModule,
    MatButtonModule,
    MatInputModule,
    MatFormFieldModule,
    BrowserModule,
    AppRoutingModule,
    BrowserAnimationsModule,
    MatRippleModule,
    MatDialogModule,
    MatIconModule,
    FormsModule,
    A11yModule,
    DragDropModule,
    MatDatepickerModule,
    MatSelectModule,
    MatOptionModule,
    MatSnackBarModule,
    ColorPickerModule,
    MatTooltipModule,
    MatChipsModule,
    MatAutocompleteModule

  ],
  providers: [
    WEB_SOCKET_SERVICE_PROVIDER,
    USER_SERVICE_PROVIDER,
    BOARD_SERVICE_PROVIDER,
    LABEL_SERVICE_PROVIDER,
    COLUMN_SERVICE_PROVIDER,
    CARD_SERVICE_PROVIDER,
    BOARD_ACCESS_SERVICE_PROVIDER,
    MOOD_SERVICE_PROVIDER,
    BOARD_STATE_SERVICE_PROVIDER
  ],
  bootstrap: [AppComponent]
})
export class AppModule {
}
