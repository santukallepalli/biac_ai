import { async, ComponentFixture, TestBed } from '@angular/core/testing';

import { OthervehicledailyreportComponent } from './othervehicledailyreport.component';

describe('OthervehicledailyreportComponent', () => {
  let component: OthervehicledailyreportComponent;
  let fixture: ComponentFixture<OthervehicledailyreportComponent>;

  beforeEach(async(() => {
    TestBed.configureTestingModule({
      declarations: [ OthervehicledailyreportComponent ]
    })
    .compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(OthervehicledailyreportComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
