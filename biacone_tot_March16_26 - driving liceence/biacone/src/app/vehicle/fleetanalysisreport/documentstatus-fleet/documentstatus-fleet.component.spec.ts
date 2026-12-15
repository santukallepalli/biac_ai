import { async, ComponentFixture, TestBed } from '@angular/core/testing';

import { DocumentstatusFleetComponent } from './documentstatus-fleet.component';

describe('DocumentstatusFleetComponent', () => {
  let component: DocumentstatusFleetComponent;
  let fixture: ComponentFixture<DocumentstatusFleetComponent>;

  beforeEach(async(() => {
    TestBed.configureTestingModule({
      declarations: [ DocumentstatusFleetComponent ]
    })
    .compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(DocumentstatusFleetComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
