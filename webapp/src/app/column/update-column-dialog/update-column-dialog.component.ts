import {Component, Inject, OnInit} from '@angular/core';
import {YesNoDialogComponent, YesNoDialogData} from "../../general/yes-no-dialog/yes-no-dialog.component";
import {MAT_DIALOG_DATA, MatDialog, MatDialogRef} from "@angular/material/dialog";
import {ColumnService} from "../services/api/column.service";
import {getLocalization, Localization} from "../../localization";
import { Column } from '../entity/column';
import {MatSnackBar} from "@angular/material/snack-bar";

@Component({
  selector: 'app-update-column-dialog',
  templateUrl: './update-column-dialog.component.html',
  styleUrls: ['./update-column-dialog.component.scss']
})
export class UpdateColumnDialogComponent implements OnInit {

  local: Localization = getLocalization()

  title: string

  allowTitle = true;
  constructor(
    public dialogRef: MatDialogRef<UpdateColumnDialogComponent>,
    @Inject(MAT_DIALOG_DATA) public column: Column,
    private dialog: MatDialog,
    private columnService: ColumnService,
    private snackbar: MatSnackBar
  ) {
    this.title = column.title
  }

  ngOnInit(): void {
  }

  validateValue() {
    this.allowTitle = this.title.length != 0
  }

  delete() {
    this.dialogRef.close()
    let deleteDialog = this.dialog.open(YesNoDialogComponent, {
      data: {
        title: this.local.deleteColumn_title,
        content: this.local.deleteColumn_content,
        no: this.local.cancel,
        yes: this.local.delete
      } as YesNoDialogData
    })
    deleteDialog.afterClosed().subscribe(confirmed => {
      if (confirmed) {
        this.columnService.deleteColumn(this.column).then(()=>{}, () => {
          this.snackbar.open("Column can't be deleted at the moment", "", {duration: 2000});
        })
      }
    })
  }
}
