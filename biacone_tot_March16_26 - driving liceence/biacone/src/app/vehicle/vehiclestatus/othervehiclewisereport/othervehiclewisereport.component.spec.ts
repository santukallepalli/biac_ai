import { async, ComponentFixture, TestBed } from '@angular/core/testing';

import { OthervehiclewisereportComponent } from './othervehiclewisereport.component';

describe('OthervehiclewisereportComponent', () => {
  let component: OthervehiclewisereportComponent;
  let fixture: ComponentFixture<OthervehiclewisereportComponent>;

  beforeEach(async(() => {
    TestBed.configureTestingModule({
      declarations: [ OthervehiclewisereportComponent ]
    })
    .compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(OthervehiclewisereportComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
