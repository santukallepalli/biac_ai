import { Component, OnInit } from '@angular/core';
import { SpinnerService } from './service/spinner.service';

@Component({
  selector: 'app-spinner',
  templateUrl: './spinner.component.html',
  styleUrls: ['./spinner.component.css']
})
export class SpinnerComponent implements OnInit {

  spinnerActive: boolean = true;

  constructor(
    public spinnerHandler: SpinnerService
  ) {
    this.spinnerHandler.showSpinner.subscribe(data => { 
      this.showSpinner(data) }
    );
  }
  showSpinner = (state: boolean): void => {
    this.spinnerActive = state;
  };

  ngOnInit(): void {
  }

}
