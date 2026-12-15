import { async, ComponentFixture, TestBed } from '@angular/core/testing';

import { OthervehiclestatusComponent } from './othervehiclestatus.component';

describe('OthervehiclestatusComponent', () => {
  let component: OthervehiclestatusComponent;
  let fixture: ComponentFixture<OthervehiclestatusComponent>;

  beforeEach(async(() => {
    TestBed.configureTestingModule({
      declarations: [ OthervehiclestatusComponent ]
    })
    .compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(OthervehiclestatusComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
