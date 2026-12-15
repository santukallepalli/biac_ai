import { async, ComponentFixture, TestBed } from '@angular/core/testing';

import { DelayIncidentRegisterComponent } from './delay-incident-register.component';

describe('DelayIncidentRegisterComponent', () => {
  let component: DelayIncidentRegisterComponent;
  let fixture: ComponentFixture<DelayIncidentRegisterComponent>;

  beforeEach(async(() => {
    TestBed.configureTestingModule({
      declarations: [ DelayIncidentRegisterComponent ]
    })
    .compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(DelayIncidentRegisterComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
